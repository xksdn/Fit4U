import os
import time
import math
import json
import re
from typing import List, Dict
from json import JSONDecodeError 
from dotenv import load_dotenv

load_dotenv('env.txt')

from fastapi import FastAPI, Request, UploadFile, File
from fastapi.responses import JSONResponse
from fastapi.middleware.cors import CORSMiddleware

from pydantic import BaseModel
import uvicorn
import apitool
from PSO_SA_Optimizer import PSO_SA_Optimizer


from langchain.schema import HumanMessage, SystemMessage
from langchain.prompts import ChatPromptTemplate
from langchain.output_parsers.structured import ResponseSchema, StructuredOutputParser
from langchain.agents import initialize_agent, AgentType
from langchain_openai import ChatOpenAI
from langchain.tools import tool
from langchain.prompts import PromptTemplate

from nutritionix import Nutritionix
import requests



translator_llm = ChatOpenAI(model="gpt-4.1", temperature=0)

nix = Nutritionix(
    app_id=os.getenv('NIX_APP_ID'),
    api_key=os.getenv('NIX_APP_KEY')
    )

# 끼니별 일일 칼로리 계산
def calculate_daily_calories(weekly_menu, translated, calorie_map):
        daily_calories = {}
        for day, meals in weekly_menu.items():
            total = 0
            for meal_items in meals.values():
                for kor, amt in meal_items.items():
                    eng = translated.get(kor, kor)
                    total += calorie_map.get(f"{eng} {amt}", {"calorie": 0})["calorie"]
            daily_calories[day] = total
        return daily_calories
    

# 한끼 최적화 함수
def optimize_meal(meal_items, translated, calorie_map, target_cal):
    food_list = []
    for kor, amt_str in meal_items.items():
        eng = translated.get(kor, kor)
        g = int(re.sub(r'[^0-9]', '', amt_str))
        # 1g 당 칼로리 얻기 (nutritionix 에서 “{eng} 1g” 으로 쿼리했다고 가정)
        cal_per_g = calorie_map.get(f"{eng} 1g", 2.0)
        food_list.append({'name': kor, 'amount': g, 'cal_per_g': cal_per_g})
    optimizer = PSO_SA_Optimizer(food_list, target_cal)
    new_amts = optimizer.optimize()
    # 다시 문자열로
    for i, f in enumerate(food_list):
        meal_items[f['name']] = f"{new_amts[i]}g"
    return meal_items


# 전체 주간 식단 조정
def adjust_weekly_menu(weekly_menu, translated, calorie_map, tdee):
    ratios = {'breakfast':0.25,'lunch':0.4,'dinner':0.35}
    for day, meals in weekly_menu.items():
        for mtype, items in meals.items():
            current = sum(
                calorie_map.get(f"{translated.get(k,k)} {v}", {"calorie":0})["calorie"]
                for k,v in items.items()
            )
            target = tdee * ratios[mtype]
            if abs(current - target) > 100:
                meals[mtype] = optimize_meal(items, translated, calorie_map, target)
    return weekly_menu

def calc_tdee(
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
    
    print(tdee)

    return int(tdee)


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
        
        print(tdee)

        return int(tdee)
    

    def translate_food_name(korean_names: List[str]) -> Dict[str, str]:
        """
        한글 음식명을 영어 단어로만 번역해 반환합니다.
        """

        korean_names_json = json.dumps(list(korean_names), ensure_ascii=False, indent=2)
        
        rendered = (
            "다음 한국 음식명을 영어 음식명으로 번역해 주세요.\n"
            "- 영어 번역만 출력하세요.\n"
            "- 아래와 같은 JSON 딕셔너리 형식으로 출력하세요:\n\n"
            "예시:\n"
            "{\n"
            "  \"김치\": \"kimchi\",\n"
            "  \"된장국\": \"soybean paste soup\"\n"
            "}\n\n"
            f"{korean_names_json}"
        )

        # rendered = prompt.format(korean_names=korean_names_json)


        messages = [
            SystemMessage(content="You are a helpful assistant specialized in food translation."),
            HumanMessage(content=rendered)
        ]
        resp = translator_llm(messages)
        
    
        return json.loads(resp.content)
    

    

    # 요청을 10개씩 나눠서 post 요청
    def lookup_calorie(nutritionix_query: str) -> Dict[str, int]:
        """
        Nutritionix에 쿼리해서 칼로리, 탄수화물, 단백질, 지방를 반환합니다.
        """
        batch_size = 10
        
        lines = [line.strip() for line in nutritionix_query.splitlines() if line.strip()]
         
        url = "https://trackapi.nutritionix.com/v2/natural/nutrients"
        headers = {
            "x-app-id":  os.getenv("NIX_APP_ID"),
            "x-app-key": os.getenv("NIX_APP_KEY"),
            "x-remote-user-id": "0",
            "Content-Type": "application/json",
        }
        
        # print("-> 함수에 들어온 쿼리: ", nutritionix_query)
        
        # resp = requests.post(url, headers=headers, json={"query": nutritionix_query})
        # resp.raise_for_status()

        # foods = resp.json().get("foods", [])
        
        # 결과: { "영어음식명+양": 칼로리 }
        result: Dict[str, dict] = {}
                
        for i in range(0, len(lines), batch_size):
            batch = lines[i : i + batch_size]
            payload = {"query": "\n".join(batch)}
            print("-> 나눠진 쿼리: ", payload)
            resp = requests.post(url, headers=headers, json=payload)
            resp.raise_for_status()
            foods = resp.json().get("foods", [])

            for query_line, food in zip(batch, foods):
                # result[query_line] = int(food["nf_calories"])
                # result[query_line] = math.ceil(food["nf_calories"])
                result[query_line] = {
                    "calorie": float(food.get("nf_calories", 0)),
                    "carbohydrate": float(food.get("nf_total_carbohydrate", 0)),
                    "protein": float(food.get("nf_protein", 0)),
                    "fat": float(food.get("nf_total_fat", 0))
                }

        
        # print("-> lookup_calorie result: ", result)

        return result
    
    

    llm = ChatOpenAI(model="gpt-4.1", temperature=0)  # key는 환경 변수 자동 인식

    agent = initialize_agent(
        max_interations=100,
        tools=[calculate_tdee],
        llm=llm,
        agent=AgentType.OPENAI_FUNCTIONS,  # 에이전트 타입
        verbose=True,  # 상세 출력 설정
    )

    response_schemas = [
        ResponseSchema(name="weekly_menu", description="일주일치 식단 JSON"),
        # ResponseSchema(name="food_calories", description="요일별·끼니별 음식별 칼로리 (예: '오트밀 50g': 190)")
    ]
    output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
    format_instructions = output_parser.get_format_instructions()

    # 입력 받을 값
    # 나이, 키, 몸무게, 신체 특이사항, 식단 특이사항, 식단 목표
    inputs = data

    height = inputs["height"]
    weight = inputs["weight"]
    age = inputs["age"]
    gender = inputs["gender"]
    activity_level = inputs["activity_level"]


    prompt_template = ChatPromptTemplate.from_messages(
        [
            SystemMessage(
        content=(
            "당신은 헬스 케어 전문 영양사입니다. calculate_tdee 도구로 TDEE를 계산하고, "
            "TDEE 칼로리에 따라 아침(25%), 점심(40%), 저녁(35%) 비율과 일일 총합이 TDEE(±5%) 이내가 되도록 양을 조정하세요.\n"
            "\n"
            "- **weekly_menu**: 반드시 **요일→끼니→음식명: 그램수** 형태의 중첩 딕셔너리로 출력합니다.\n"
            "- `weekly_menu[\"monday\"][\"breakfast\"]` 는 **딕셔너리** 여야 합니다. "
            "  ```jsonc\n"
            "  \"weekly_menu\": {\n"
            "    \"monday\": {\n"
            "      \"breakfast\": {\"닭가슴살 샐러드\":\"100g\", \"방울토마토\":\"100g\" …},\n"
            "      \"lunch\":    {…},\n"
            "      \"dinner\":   {…}\n"
            "    },\n"
            "    …\n"
            "  }\n"
            "  ```\n"
            "\n"
            # "그 후 각 음식에 대해 lookup_calorie(food_name, amount)를 호출하여 칼로리를 계산하고 "
            # "- **food_calories**: **요일→끼니→음식명: 칼로리** 중첩 딕셔너리로 출력합니다.\n"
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

    # print("-> 생성된 식단: ", raw_output) # 여기서 식단 생성 완료
    
    parsed = output_parser.parse(raw_output)
    
    weekly_menu = parsed["weekly_menu"]
    
    food_names = set() # 음식 이름 리스트

    for day_meals in weekly_menu.values(): # monday : {}, tuesday: {} .... 
        for meal_items in day_meals.values(): # breakfast : {}, lunch : {}....    # meal_items: List[Dict[str,str]]
            for entry in meal_items:  # {"오트밀": "60g", "삶은 달걀" : "2개"}...                  # entry: Dict[kor_name, amount]
                kor_name = entry # "오트밀", "삶은 달걀" .....
                food_names.add(kor_name)

    # print(food_names)
    
    #-----------------------------------------------------------------------------------
    # 여기까지 음식명만 추출 성공
    
    translated = translate_food_name(food_names)
    
    query_lines = []
    # for day_meals in weekly_menu.values():
    #     for meal_items in day_meals.values():   # meal_items: Dict[kor_name, amount]
    #         for entry in meal_items:                     # entry: Dict[kor_name, amount]
    #             kor_name, amount = next(iter(entry.items()))
    #             eng_name = translated.get(kor_name, kor_name)
    #             query_lines.append(f"{eng_name} {amount}")
    for day_meals in weekly_menu.values():  # monday : {}, tuesday: {} ....  
        for meal_items in day_meals.values(): # breakfast : {}, lunch : {}....      # meal_items: List[Dict[str,str]]
            for kor_name, amount_str in meal_items.items(): # {"오트밀": "60g", "삶은 달걀" : "2개"}...  # entry: {"현미밥":"200g"} 또는 {"삶은계란":"2개(120g)"}
                # kor_name, amount_str =  "오트밀" , "60g"
                # 1) 괄호 안에 “숫자+단위” 가 있으면 그걸 쓰고
                m = re.search(r'\((\d+)(g|ml)\)', amount_str)
                if m:
                    qty_unit = m.group(1) + m.group(2)
                else:
                    # 2) 없으면 “숫자+단위” 형태 (ex. "200g", "100ml")를 찾아서
                    m2 = re.match(r'(\d+)(g|ml)', amount_str)
                    if m2:
                        qty_unit = m2.group(1) + m2.group(2)
                    else:
                        # 3) 그래도 못 찾으면 원본 그대로
                        qty_unit = amount_str

                eng_name = translated.get(kor_name, kor_name)
                query_lines.append(f"{eng_name} {qty_unit}")
                

    nutritionix_query = "\n".join(query_lines)
    
    # lookup_calorie(nutritionix_query)
    #----------------------------------------------------------------------------
    # {'oatmeal 60g': 42, 'low fat milk 200ml': 86, .....
    # 추출 완료
    
    # 이 아래는 아직 수정 전
    #--------------------------------------------------------------------
    # food_calories = {}
    # daily_calories = {}
    calorie_map = lookup_calorie(nutritionix_query)

    # 여기서 최적화 루틴 호출
    #---------------------------------------------------------------------
    tdee = calc_tdee(
        height,
        weight,
        age,
        gender,
        activity_level
    ) 

    adjust_menu = adjust_weekly_menu(
        weekly_menu, translated, calorie_map, tdee
    )

    parsed["weekly_menu"] = adjust_menu
    #--- 여기서 새롭게 수정된 일주일 식단 완성됨.

    # 최종 최적화 된 메뉴로부터 다시 칼로리 검색 및 출력
    final_queries = []
    for day_meals in adjust_menu.values():
        for meal_items in day_meals.values():
            for kor, amt in meal_items.items():
                eng = translated.get(kor, kor)
                final_queries.append(f"{eng} {amt}")
    
    # 칼로리 얻는 코드
    final_cal_map = lookup_calorie("\n".join(final_queries))

    final_food_calories = {}
    final_daily_calories = {}

    for day, meals in adjust_menu.items():
        day_map = {}
        day_total = 0
        # 세 끼리스트를 합쳐서 각 entry마다 kor_name, amount 추출
        for meal_items in meals.values():  # breakfast : {}, lunch : {}....    # meal_items: List[Dict[str,str]]
            for kor_name, amount in meal_items.items():  #                # entry: {"현미밥":"150g"}
                eng_name = translated.get(kor_name, kor_name)
                key = f"{eng_name} {amount}"
                nut = final_cal_map.get(key, {"calorie":0,"carbohydrate":0,"protein":0,"fat":0})
                
                # print("-> cal 추출 결과: ", cal)

                name = f"{kor_name} {amount}"
                day_map[name] = nut
                day_total += int(nut["calorie"])
        
        final_food_calories[day] = day_map
        final_daily_calories[day] = day_total



    # for day, meals in weekly_menu.items(): # day에는 요일, meals에는 끼니별 딕셔너리가 들어감
    #     day_map = {}
    #     total_cal = 0

    #     # 세 끼리스트를 합쳐서 각 entry마다 kor_name, amount 추출
    #     for meal_items in meals.values():  # breakfast : {}, lunch : {}....    # meal_items: List[Dict[str,str]]
    #         for kor_name, amount in meal_items.items():  #                # entry: {"현미밥":"150g"}
    #             eng_name = translated.get(kor_name, kor_name)
    #             key = f"{eng_name} {amount}"
    #             cal = calorie_map.get(key, 100)
                
    #             # print("-> cal 추출 결과: ", cal)

    #             name = f"{kor_name} {amount}"
    #             day_map[name] = cal
    #             total_cal += cal

    #     food_calories[day]  = day_map
    #     daily_calories[day] = total_cal


    # # 결과 합치기
    # parsed["food_calories"] = food_calories
    # parsed["daily_calories"] = daily_calories
    parsed["food_calories"] = final_food_calories
    parsed["daily_calories"] = final_daily_calories
    
    print("최종 리턴 JSON:", json.dumps(parsed, ensure_ascii=False, indent=2))


    return JSONResponse(content=parsed)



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
    # print("-> food_proc 호출됨.")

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
        # print("-> data: ", data)

        result = generate_weekly_meal_plan(data)
        # print("-> result: ", result)
        
        return result
    
    except Exception as e:
        return JSONResponse(
            status_code = 500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )

        
        

if __name__ == "__main__":
    # uvicorn.run("resort_auth:app", host="121.78.128.17", port=8000, reload=True) # Gabia 할당 불가
    # resort_v7sbm3c_llm_auth.py
    uvicorn.run("food_fastAPI_main:app", host="0.0.0.0", port=8000, reload=True)


    """
    activate ai
    cd foodAI
    python food_fastAPI_main.py
    """