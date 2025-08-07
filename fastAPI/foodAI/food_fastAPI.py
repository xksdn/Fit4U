import os
import time
import json
from typing import List, Dict
from json import JSONDecodeError 

from fastapi import FastAPI, Request, UploadFile, File
from fastapi.responses import JSONResponse
from fastapi.middleware.cors import CORSMiddleware

from pydantic import BaseModel
import uvicorn
import apitool
from dotenv import load_dotenv

from langchain.schema import HumanMessage, SystemMessage
from langchain.prompts import ChatPromptTemplate
from langchain.output_parsers.structured import ResponseSchema, StructuredOutputParser
from langchain.agents import initialize_agent, AgentType
from langchain_openai import ChatOpenAI
from langchain.tools import tool



def generate_weekly_meal_plan(data: dict) -> dict:

    @tool
    def calculate_tdee(
        height: float, weight: float, age: int, gender: str, activity_level: str
    ) -> int:
        """
        - BMR 계산식 사용
        - 활동량에 따라 TDEE 반환
        """
        # 1) BMR
        if gender.lower() in ("male", "남성"):
            bmr = 10 * weight + 6.25 * height - 5 * age + 5
        else:
            bmr = 10 * weight + 6.25 * height - 5 * age - 161

        # 2) 활동 계수
        factors = {
            "sedentary": 1.2,
            "light": 1.375,
            "moderate": 1.55,
            "active": 1.725,
            "very_active": 1.9,
        }
        factor = factors.get(activity_level, 1.55)
        tdee = bmr * factor

        return int(tdee*2)


    llm = ChatOpenAI(model="gpt-4o-mini", temperature=0)  # key는 환경 변수 자동 인식

    agent = initialize_agent(
        tools=[calculate_tdee],
        llm=llm,
        agent=AgentType.OPENAI_FUNCTIONS,  # 에이전트 타입
        verbose=True,  # 상세 출력 설정
    )

    response_schemas = [
        ResponseSchema(name="weekly_menu", description="일주일치 식단 JSON"),
        ResponseSchema(name="food_calories", description="요일별·끼니별 음식별 칼로리 (예: '오트밀 50g': 190)")
    ]
    output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
    format_instructions = output_parser.get_format_instructions()

    # 입력 받을 값
    # 나이, 키, 몸무게, 신체 특이사항, 식단 특이사항, 식단 목표
    inputs = data

    prompt_template = ChatPromptTemplate.from_messages(
        [
            SystemMessage(
                        content=(
            "당신은 헬스 케어 전문 영양사입니다. calculate_tdee 도구로 TDEE를 계산하고, "
            "TDEE 칼로리에 따라 아침(25%), 점심(40%), 저녁(35%) 비율과 일일 총합이 TDEE(±5%) 이내가 되도록 양을 조정하세요.\n"
            "\n"
            "- **weekly_menu**: 반드시 **요일→끼니→음식명: 그램수** 형태의 중첩 딕셔너리로 출력합니다.\n"
            "  ```jsonc\n"
            "  \"weekly_menu\": {\n"
            "    \"monday\": {\n"
            "      \"breakfast\": {\"닭가슴살 샐러드\":\"100g\", …},\n"
            "      \"lunch\":    {…},\n"
            "      \"dinner\":   {…}\n"
            "    },\n"
            "    …\n"
            "  }\n"
            "  ```\n"
            "\n"
            "그 후 각 음식에 대해 칼로리를 계산하고 "
            "- **food_calories**: **요일→끼니→음식명: 칼로리** 중첩 딕셔너리로 출력합니다.\n"
        )
            ),
            HumanMessage(
                content=f"""
    다음 사용자 정보를 기반으로 동작하세요:

    height = {inputs["height"]}
    weight = {inputs["weight"]}
    age = {inputs["age"]}
    gender = "{inputs["gender"]}"
    activity_level = "{inputs["activity_level"]}"
    diet_conditions = {inputs["diet_conditions"]}
    health_conditions = {inputs["health_conditions"]}
    goal = "{inputs["goal"]}"

    - 체중감량: TDEE*0.80~0.90, 단백질 1.4~2.0g/kg  
    - 체중증가: TDEE*1.10~1.20, 단백질 1.6~2.2g/kg  
    - 체중유지: TDEE*1.00, 매크로 45:25:30  
    - 근육증가: TDEE*1.10~1.15, 단백질 1.8~2.2g/kg, 탄수화물 ↑  
    - 건강개선: TDEE*1.00, 매크로 40:30:30±5, 식이섬유·미네랄 강화  

    1. 위 정보를 기반으로 calculate_tdee(height, weight, age, gender, activity_level)를 호출해 TDEE를 계산하세요.
    2. TDEE 칼로리에 따라 아침(25%), 점심(40%), 저녁(35%) 비율로 메뉴를 구성하세요.
    3. 알러지와 질환에 맞지 않는 식품은 제외하고, 부족한 영양소는 대체 식품으로 보완하세요.
    4. 결과는 아래 JSON 형식으로 출력하세요:
    
    - 반드시 한국어(한글) 음식명**으로만 7일치 식단을 만들어야 합니다.
    - 각 요일은 반드시 영어 소문자 `breakfast`,`lunch`,`dinner` 만 사용하세요.
    - 각 끼니의 값은 JSON 배열이어야 합니다.

    {format_instructions}

    """
            ),
        ]
    )

    format_instructions = (
        f"결과는 아래 JSON 형식으로 출력하세요:\n```json\n{format_instructions}\n```"
    )


    messages = prompt_template.format_prompt(
        **inputs, format_instructions=format_instructions
    ).to_messages()

    raw_output = agent.run(messages)

    print(raw_output)


    parsed = output_parser.parse(raw_output)
    
    food_cal = parsed["food_calories"]   # {"Monday": {"오트밀 50g": 190,...}, ...}
    daily_calories = {}
    for day, v in food_cal.items():
        if isinstance(v, dict):
            daily_calories[day] = sum(v.values())
        else:
            daily_calories[day] = v

    # 4) 최종 결과에 daily_calories 추가
    parsed["daily_calories"] = daily_calories
    
    parsed = apitool.trim_strings(parsed)
    
    # weekly_menu = parsed["weekly_menu"]
    
    # for day, meals in weekly_menu.items():
    #     for meal in ("breakfast", "lunch", "dinner"):
    #         items = meals.get(meal)
    #         if isinstance(items, str):
    #             # "A, B, C" → ["A","B","C"]
    #             meals[meal] = [s.strip() for s in items.split(",") if s.strip()]
    #         elif isinstance(items, list):
    #             # 이미 리스트라면 그대로 사용
    #             meals[meal] = items
    #         else:
    #             # 혹시 None 이나 다른 타입이면 빈 리스트로 안전하게
    #             meals[meal] = []

    # # 수정한 weekly_menu를 parsed에 다시 넣어줍니다.
    # parsed["weekly_menu"] = weekly_menu
    
    # print(json.dumps(weekly_menu, ensure_ascii=False, indent=2))
    return parsed



app = FastAPI()

dotenv_path = './env.txt'
load_dotenv(dotenv_path)

SpringBoot_FastAPI_KEY = os.getenv('SpringBoot_FastAPI_KEY')

# 확인
print("-> SpringBoot_FastAPI_KEY Loaded key:", SpringBoot_FastAPI_KEY)

# CORS 설정 (브라우저 스크립트용)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/")
def test():
    return {"resort": "Spring Boot team6 project"}


@app.post("/food")
async def food_proc(request: Request):
    print("-> food_proc 호출됨.")

    # 1) JSON 파싱 에러 처리
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code = 400,
            content = {"error":"유효하지 않은 JSON입니다.", "detail": str(e)}
        )
    
    # 2) 본 처리 및 일반 예외 처리
    try:
        # 키 검증
        if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
            return JSONResponse(
                status_code=401,
                content={"error": "정상적이지 않은 접근입니다."}
            )
        
        # 1) 데이터 준비
        print("-> data: ", data)

        result = generate_weekly_meal_plan(data)
        print("-> result: ", result)
        
        return result
    
    except Exception as e:
        return JSONResponse(
            status_code = 500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )

        
        

if __name__ == "__main__":
    # uvicorn.run("resort_auth:app", host="121.78.128.17", port=8000, reload=True) # Gabia 할당 불가
    # resort_v7sbm3c_llm_auth.py
    uvicorn.run("food_fastAPI:app", host="0.0.0.0", port=8002, reload=True)


    """
    activate ai
    cd fastAI
    python food_fastAPI.py
    """