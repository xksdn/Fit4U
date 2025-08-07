from difflib import get_close_matches
import os
import re
import time
import json
from json import JSONDecodeError
from typing import Any, Dict, List 
import pandas as pd

from fastapi import FastAPI, Request, UploadFile, File
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse

import uvicorn
from dotenv import load_dotenv
from langchain_openai import ChatOpenAI
from langchain_core.messages import HumanMessage, SystemMessage
from langchain_core.output_parsers import StrOutputParser 
from langchain_core.prompts import ChatPromptTemplate, PromptTemplate
from langchain.output_parsers.structured import ResponseSchema, StructuredOutputParser
from langchain_core.exceptions import OutputParserException
from langchain.agents import initialize_agent, AgentType
from langchain.tools import tool

import apitool

llm = ChatOpenAI(model="gpt-4.1", temperature=0) # Key는 환경 변수 자동 인식, OPENAI_API_KEY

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

# 2) 출력 스키마 & 파서 설정
response_schemas = [
    ResponseSchema(name="day", description="날짜 (예: 1)"),
    ResponseSchema(name="exercise", description="그 날의 루틴")
]
output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
format_instructions = output_parser.get_format_instructions()

def record_to_minutes(set_count, count_per_set, unit):
    """
    세트수, 세트당 횟수/시간, 단위 → 총 운동 시간(분) 변환
    """
    unit = str(unit).strip().lower()
    if unit in ["분", "minute", "minutes"]:
        return set_count * count_per_set
    elif unit in ["초", "second", "seconds"]:
        return set_count * count_per_set / 60
    elif unit in ["개", "회", "times"]:
        # '개', '회'는 1회당 평균 4초라고 가정 (적당히 조정 가능)
        total_seconds = set_count * count_per_set * 4
        return total_seconds / 60
    else:
        return 0  # 알 수 없는 단위면 0

mets_df = pd.read_csv("METs_copy.csv")

mets_names = mets_df["운동명"].tolist()

def find_best_mets(exercise_name):
    """
    가장 비슷한 운동명 찾아보기 (최대 1개, 유사도 0.6 이상)
    """
    matches = get_close_matches(exercise_name, mets_names, n=1, cutoff=0.6)
    if matches:
        matched_name = matches[0]
        mets_value = mets_df[mets_df["운동명"] == matched_name]["단위체중당에너지소비량"].values[0]
        return float(mets_value)
    else:
        return 5.0

def calc_exercise_kcal(exercise_name, minutes, user_weight):
    """
    METs를 사용하여 운동 소모 칼로리 게산
    """
    mets = find_best_mets(exercise_name)
    if mets is None:
        return 0
    hours = minutes / 60
    kcal = mets * user_weight * hours
    return round(kcal, 1)

def calculate_tdee(user_info: dict, period: int):
    
    height = user_info["height"]
    weight = user_info["weight"]
    goal_weight = user_info['goal_weight']
    age = user_info["age"]
    gender = user_info["gender"]
    activity_level = user_info["activity_level"]
    goal = user_info['goal']
    goal_tdee = (weight - goal_weight) * 7700 / period
    
    """
     - BMR 계산식 사용
     - 활동량에 따라 TDEE 반환
    """
    # 1) BMR
    if gender.lower() in ("male", "남성"):
        bmr = 10 * weight + 6.25 * height -5 * age + 5
    else:
        bmr = 10 * weight + 6.25 * height -5 * age - 161
    
    
    # 2) 활동 계수
    factors = {
        "거의 없음": 1.2,
        "가벼운 운동 (주 1~2일)": 1.375,
        "중간 강도의 운동 (주 3~5일)": 1.55,
        "활발한 운동 (주 6~7일)": 1.725,
        "운동 선수": 1.9
    }
    factor = factors.get(activity_level, 1.55)
    tdee = bmr * factor
    
    # 3) 목표 tdee 설정
    if goal_tdee >= 1100 :
        change_tdee = tdee + 1100
    else :
        change_tdee = tdee + goal_tdee
        
    # 4) 목표에 따른 spec 설정
    if goal == '체중감량':
        spec = """
        - 유산소 운동(빠르게 걷기, 조깅 등)을 우선적으로 포함하고, 근육량 유지를 위한 가벼운 근력 운동을 병행해야 합니다. 
        - 고강도 운동은 체력 상태에 맞춰 조절하며, 관절에 무리가 가지 않도록 주의합니다."
        """
    elif goal == '체중유지':
        spec = """
        - 유산소와 근력 운동을 균형 있게 구성하여 현재 체중을 유지할 수 있도록 합니다. 
        - 무리한 운동보다는 꾸준히 할 수 있는 운동 위주로 구성하며, 전신을 고르게 사용하는 루틴이 필요합니다. 
        - 다양한 종류의 운동을 통해 지루함을 줄이고 지속성을 높입니다.
        """        
    elif goal == '근육증가':
        spec = """
        - 웨이트 트레이닝 등 저항 운동을 중심으로 구성하며, 점진적인 중량 증가와 세트 구성이 중요합니다. 
        - 근육군 분할(가슴/등, 하체, 어깨 등) 루틴을 활용할 수 있고, 유산소는 최소화하거나 가벼운 강도로 유지합니다. 
        """    
    elif goal == '건강개선':
        spec = """
        - 무리가 가지 않는 범위 내에서 전신을 사용하는 가벼운 유산소와 전신 스트레칭, 기초 근력 운동을 포함합니다. 
        - 심폐기능 향상, 유연성 증가, 스트레스 완화를 중심으로 구성하며, 꾸준히 할 수 있는 루틴이 우선시됩니다.
        """    
    
    return int(tdee), int(change_tdee), str(spec)

def add_kcal_to_routine(routine: List[Dict[str, Any]], user_weight: float) -> List[Dict[str, Any]]:
    for day in routine:
        for exercise in day["exercises"]:
            name = exercise["exercise_name"]
            sets = exercise["set_cnt"]
            reps = exercise["cnt"]
            unit = exercise["unit"]

            minutes = record_to_minutes(sets, reps, unit)
            
            kcal = calc_exercise_kcal(name, minutes, user_weight)
            exercise["kcal"] = kcal
    return routine

def ask_mets_from_llm(exercise_name: str) -> float:
    prompt = f"""
    '{exercise_name}'이라는 운동의 METs 값을 알려줘.
    METs는 운동의 강도를 수치화한 값이며, 일반적인 범위는 2~18 사이입니다.
    정확한 수치를 숫자만 간결히 알려줘. 예: 7.5
    """
    response = llm.invoke([HumanMessage(content=prompt)])
    try:
        val = float(re.findall(r'\d+\.?\d*', response.content)[0])
        return round(val, 1)
    except Exception:
        return 5.0  # 기본값
        
def find_best_mets(exercise_name):
    """
    METs 값을 찾되, 유사한 항목이 없으면 LLM에게 질문하여 METs를 받아오고 CSV에 저장
    """
    matches = get_close_matches(exercise_name, mets_names, n=1, cutoff=0.5)

    if matches:
        matched_name = matches[0]
        mets_value = mets_df[mets_df["운동명"] == matched_name]["단위체중당에너지소비량"].values[0]
        return float(mets_value)
    else:
        # GPT에게 요청
        mets = ask_mets_from_llm(exercise_name)
        save_new_mets(exercise_name, mets)
        return mets

def generate_routine_by_goal(user_info: dict, tdee: int, change_tdee: int, spec: str, can: str):
    print("-> generate_routine_by_goal")
    goal = user_info["goal"]

    inputs = {
        "system": "너는 맞춤형 운동 코치야.",
        "user_info": json.dumps(user_info, ensure_ascii=False, indent=2),
        "goal": goal,
        "tdee": tdee,
        "change_tdee": change_tdee - tdee,
        "can": can,
        "spec": spec
    }
    
    routine_prompt = PromptTemplate.from_template(
    """
    {system}

    - 목표: {goal}
    - TDEE: {tdee}
    - 목표 TDEE 증가량: {change_tdee}
    - 사용자 정보: {user_info}
    - 기구 사용 가능 여부 : {can} (가능: 헬스장 기구 사용 가능 / 불가능: 맨몸 운동이나 간단한 도구만 가능)
    - 특이사항: {spec}

    다음 조건에 맞는 운동 루틴을 7일치 생성해줘.
    - 하루의 운동 구성은 스트레칭 제외 4~7개 사이의 1시간 이하의 운동을 구성
    - 운동 구성 중 걷기나 달리기가 들어갈 경우 걷기나 달리기를 제외한 4~7개 사이의 30분 ~ 1시간 사이의 운동을 구성
    - 목표 TDEE 증가량과 특이사항을 참고하여 구성
    - JSON 배열 형식으로 반환
    - day: 날짜 (int)
    - exercises는 하루치 루틴 목록이며 각 운동은 다음 필드를 포함:
    - exercise_name: 정확한 운동명 (string)
    - set_cnt: 세트 수 (int, 예: 3)
    - cnt: 각 세트의 반복 횟수 또는 시간 (int)
    - unit: 단위를 의미 개수인지 시간인지 (string)
    """)

    pipeline = routine_prompt | llm
    
    for attempt in range(3):
        try:
            raw_output = pipeline.invoke(inputs)
            print("-> raw_output:", raw_output.content)
            
            json_string = extract_json_array_from_text(raw_output.content)
            result = json.loads(json_string)
            break
        except (json.JSONDecodeError, ValueError) as e:
            if attempt < 2:
                continue
            else:
                return JSONResponse(
                    status_code=500,
                    content={"error": "LLM 출력 파싱 실패", "detail": str(e)}
                )
    print("-> result:", result)
    return result

def refine_routine_by_diff(user_info: dict, routine: List[Dict[str, Any]], diff: str, tdee: int, change_tdee: int, spec: str, can: str):
    print("-> refine_routine_by_diff")
    goal = user_info["goal"]
    
    inputs = {
        "system": "너는 맞춤형 운동 트레이너야.",
        "routine": json.dumps(routine, ensure_ascii=False, indent=2),
        "tdee": tdee,
        "change_tdee": change_tdee - tdee,
        "diff": diff,
        "spec": spec,
        "can": can
    }
    
    routine_prompt = PromptTemplate.from_template(
    """
    {system}

    - TDEE: {tdee}
    - 목표 대사량 증가량: {change_tdee}
    - 운동 경험: {diff}
    - 특이사항: {spec}
    - 기구 사용 가능 여부 : {can} (가능: 헬스장 기구 사용 가능 / 불가능: 맨몸 운동이나 간단한 도구만 가능)
    
    기존 운동 루틴인 {routine}을 다음 조건를 고려하여 수정
    - TDEE와 목표 대사량 증가량를 고려하여 수정
    - 운동 경험을 참고하여 난이도를 설정하고 그에 맞는 운동을 재구성    
    - 기구 사용 가능 여부를 반드시 고려하여 사용 가능한 도구로 구성된 운동으로 구성
    - 하루의 운동 구성은 스트레칭 제외 4~7개 사이의 1시간 이하의 운동을 구성
    - 운동 구성 중 걷기나 달리기가 들어간 경우 걷기나 달리기를 제외한 4~7개 사이의 30분 ~ 1시간 사이의 운동루틴으로 구성
    - JSON 배열 형식으로 반환
    - day: 날짜 (int)
    - change: 기존 루틴에서 변경된 운동 목록들을 기재 (ex 윗몸 일으키기 -> 스쿼트) (string)
    - exercises는 하루치 루틴 목록이며 각 운동은 다음 필드를 포함:
    - exercise_name: 정확한 운동명 (string)
    - set_cnt: 세트 수 (int, 예: 3)
    - cnt: 각 세트의 반복 횟수 또는 시간 (int)
    - unit: 단위를 의미 개수인지 시간인지 (string)
    """)

    pipeline = routine_prompt | llm
    
    for attempt in range(3):
        try:
            raw_output = pipeline.invoke(inputs)
            print("-> raw_output:", raw_output.content)
            
            json_string = extract_json_array_from_text(raw_output.content)
            result = json.loads(json_string)
            break
        except (json.JSONDecodeError, ValueError) as e:
            if attempt < 2:
                continue
            else:
                return JSONResponse(
                    status_code=500,
                    content={"error": "LLM 출력 파싱 실패", "detail": str(e)}
                )
    return result

def refine_routine_by_health_conditions(user_info: dict, routine: List[Dict[str, Any]]):
    print("-> refine_routine_by_health_conditions")
    health_conditions = user_info["health_conditions"]
    
    inputs = {
        "system": "너는 맞춤형 운동 트레이너야.",
        "routine": json.dumps(routine, ensure_ascii=False, indent=2),
        "health_conditions": health_conditions
    }
    
    routine_prompt = PromptTemplate.from_template(
    """
    {system}

    - 건강 특이사항: {health_conditions}
    - 기존 루틴: {routine}
    
    기존 운동 루틴인 {routine}의 운동들을 다음 조건를 고려하여 수정
    아래의 조건에 따라 반드시 건강 특이사항을 최우선으로 고려하여 루틴을 수정하십시오:

    0. 건강 특이사항이 명시되지 않았다면 6, 7번 조건만 검토하십시오.
    1. 건강 특이사항과 관련하여 통증 유발 가능성이 있는 운동은 **모두 제외**하십시오.
    2. 제외된 운동은 가능한 경우 **비슷한 칼로리 소모량을 가진 안전한 대체 운동**으로 교체하십시오.
       - 대체 운동은 반드시 해당 부위에 **무리를 주지 않아야 합니다.**
    3. 만약 적절한 대체 운동이 없는 경우, 해당 날짜는 **휴식일로 구성하거나 가벼운 스트레칭만 구성**하십시오.
    4. 기존 루틴을 무작정 유지하지 말고, **건강 상태를 기준으로 수정**하십시오.
    5. 매일 운동 kcal 총합(`kcal`)은 유지하려고 노력하되, **안전성이 우선입니다.**
    6. 하루의 운동 구성은 스트레칭 제외 4~7개 사이의 1시간 이하의 운동을 구성
    7. 운동 구성 중 걷기나 달리기가 들어간 경우 걷기나 달리기를 제외한 4~7개 사이의 30분 ~ 1시간 사이의 운동루틴으로 구성
    
    - JSON 배열 형식으로 반환
    - day: 날짜 (int)
    - change: 기존 루틴에서 변경된 운동 목록들을 기재 (ex 윗몸 일으키기 -> 스쿼트) (string)
    - exercises는 하루치 루틴 목록이며 각 운동은 다음 필드를 포함:
    - exercise_name: 정확한 운동명 (string)
    - set_cnt: 세트 수 (int, 예: 3)
    - cnt: 각 세트의 반복 횟수 또는 시간 (int)
    - unit: 단위를 의미 개수인지 시간인지 (string)
    """)
    
    pipeline = routine_prompt | llm
    
    for attempt in range(3):
        try:
            raw_output = pipeline.invoke(inputs)
            print("-> raw_output:", raw_output.content)
            
            json_string = extract_json_array_from_text(raw_output.content)
            result = json.loads(json_string)
            break
        except (json.JSONDecodeError, ValueError) as e:
            if attempt < 2:
                continue
            else:
                return JSONResponse(
                    status_code=500,
                    content={"error": "LLM 출력 파싱 실패", "detail": str(e)}
                )
    print("-> result:", result)
    return result

def calculate_change_tdee(tdee: int, user_info: dict, period: int):
    goal = user_info['goal']
    weight = user_info['weight']
    goal_weight = user_info['goal_weight']
    goal_tdee = (weight - goal_weight) * 7700 / period
    if goal_tdee >= 1100 :
        change_tdee = tdee + 1100
    else :
        change_tdee = tdee + goal_tdee

    if goal == '체중감량':
        spec = """
        - 유산소 운동(빠르게 걷기, 조깅 등)을 우선적으로 포함하고, 근육량 유지를 위한 가벼운 근력 운동을 병행해야 합니다. 
        - 고강도 운동은 체력 상태에 맞춰 조절하며, 관절에 무리가 가지 않도록 주의합니다."
        """
    elif goal == '체중유지':
        spec = """
        - 유산소와 근력 운동을 균형 있게 구성하여 현재 체중을 유지할 수 있도록 합니다. 
        - 무리한 운동보다는 꾸준히 할 수 있는 운동 위주로 구성하며, 전신을 고르게 사용하는 루틴이 필요합니다. 
        - 다양한 종류의 운동을 통해 지루함을 줄이고 지속성을 높입니다.
        """        
    elif goal == '근육증가':
        spec = """
        - 웨이트 트레이닝 등 저항 운동을 중심으로 구성하며, 점진적인 중량 증가와 세트 구성이 중요합니다. 
        - 근육군 분할(가슴/등, 하체, 어깨 등) 루틴을 활용할 수 있고, 유산소는 최소화하거나 가벼운 강도로 유지합니다. 
        """    
    elif goal == '건강개선':
        spec = """
        - 무리가 가지 않는 범위 내에서 전신을 사용하는 가벼운 유산소와 전신 스트레칭, 기초 근력 운동을 포함합니다. 
        - 심폐기능 향상, 유연성 증가, 스트레스 완화를 중심으로 구성하며, 꾸준히 할 수 있는 루틴이 우선시됩니다.
        """    
    return change_tdee, spec

def extract_json_array_from_text(text: str):
    """
    GPT 출력에서 JSON 배열 [ {...}, {...} ] 부분만 정확히 추출
    """
    try:
        # 가장 바깥쪽 대괄호 기준으로 JSON 배열 추출
        first_bracket = text.index('[')
        last_bracket = text.rindex(']')
        json_part = text[first_bracket:last_bracket+1]
        return json_part
    except ValueError:
        raise ValueError("LLM 응답에서 유효한 JSON 배열을 찾지 못했습니다.")

# tools = [calculate_tdee]

# # 에이전트 생성
# agent = initialize_agent(
#     tools=tools,
#     llm=llm,
#     agent=AgentType.OPENAI_FUNCTIONS,  # or zero-shot-react-description
#     verbose=True
# )

@app.post("/routine")
async def routine_proc(request: Request):
    print('-> routine_proc 호출됨')
    start_total = time.perf_counter()

    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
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
        user_info = data['user_info']  # 예: 딕셔너리 또는 문자열
        # period = data['period']
        diff_check = data['diff']
        period = data['period']
        can = data['can']
        
        if diff_check == '초급':
            diff = (
                "운동을 해본 적 없거나 경험이 아주 적은 상황. "
                "체력이 낮고 운동 후 회복 시간이 오래 걸릴 수 있음. "
                "자세나 운동 방법에 대한 이해도가 낮아 부상 위험이 있으므로, "
                "쉬운 동작과 저강도 루틴 중심으로 구성되어야 함. "
                "복잡한 기구나 고강도 인터벌 운동은 피해야 함."
            )
        elif diff_check == '중급':
            diff = (
                "운동을 간헐적으로 해본 적이 있고, 기본적인 동작은 익숙한 편임. "
                "운동에 대한 관심이 있으며 어느 정도 체력도 있음. "
                "중간 강도의 루틴도 소화 가능하나, 특정 고강도 루틴은 조절이 필요함. "
                "복잡하지 않은 기구나 맨몸 위주 운동이 적합함."
            )
        else:
            diff = (
                "자주 운동을 하며 운동에 대한 지식이 해박함. "
                "운동 습관이 잡혀 있고 고강도 루틴도 무리 없이 수행 가능함. "
                "운동 기구 활용, 근육 분할 루틴, 인터벌 트레이닝 등 고급 구성도 수용 가능. "
                "그러나 여전히 부상 방지를 위해 체력과 건강 상태를 반영한 조절은 필요함."
            )
        
        tdee, change_tdee, spec = calculate_tdee(user_info, period)
            
        routine1 = generate_routine_by_goal(user_info, tdee, change_tdee, spec, can)
        
        routine2 = refine_routine_by_diff(user_info, routine1, diff, tdee, change_tdee, spec, can)
        
        routine3 = refine_routine_by_health_conditions(user_info, routine2)
        
        routine4 = add_kcal_to_routine(routine3, user_info["weight"])
        
        print("현재 대사량 : " , tdee)  
        print("✅ 최종 결과물(JSON):")
        print(json.dumps(routine4, indent=2, ensure_ascii=False))
        
        total_time = time.perf_counter() - start_total
        print(f"🕒 전체 요청 처리 시간: {total_time:.3f}초")
        
        return JSONResponse(
            content={
                "tdee": tdee,
                "routine": routine4
            }# ,
            # media_type="application/json; charset=utf-8"
        )

    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )


if __name__ == "__main__":
    uvicorn.run("exercise_routine:app", host="0.0.0.0", port=8000, reload=True)
    
    
'''
activate ai
cd contentAI
python exercise_routine.py
'''