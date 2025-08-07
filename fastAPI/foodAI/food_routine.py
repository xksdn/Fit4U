import json
from typing import List, Dict

from langchain.schema import HumanMessage, SystemMessage
from langchain.prompts import ChatPromptTemplate
from langchain.output_parsers.structured import ResponseSchema, StructuredOutputParser
from langchain.agents import initialize_agent, AgentType
from langchain_openai import ChatOpenAI
from langchain.tools import tool


@tool
def calculate_tdee(height: float, weight: float, age: int,
                   gender: str, activity_level: str) -> int:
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
    
    return int(tdee)


llm = ChatOpenAI(model="gpt-4o-mini", temperature=0) # key는 환경 변수 자동 인식

agent = initialize_agent(
    tools=[calculate_tdee],
    llm=llm,
    agent=AgentType.OPENAI_FUNCTIONS, # 에이전트 타입
    verbose=True  # 상세 출력 설정
)

response_schemas = [
    ResponseSchema(name="weekly_menu", description="일주일치 식단 JSON")
]
output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
format_instructions = output_parser.get_format_instructions()

# 입력 받을 값
# 나이, 키, 몸무게, 신체 특이사항, 식단 특이사항, 식단 목표
inputs = {
    "height": 170,
    "weight": 65,
    "age": 30,
    "gender": "남성",
    "activity_level": "중간 강도의 운동 (주 3~5일)",
    "allergies": ", ".join(["우유", "땅콩"]),
    "conditions": ", ".join(["고지혈증"]),
    "goal": "감량",
}

prompt_template = ChatPromptTemplate.from_messages([
    SystemMessage(content="당신은 식단 추천 AI입니다. 사용자의 TDEE를 먼저 계산한 후, 그것을 바탕으로 식단을 구성하세요."),
    HumanMessage(content=f"""
다음 사용자 정보를 기반으로 동작하세요:

height = {inputs["height"]}
weight = {inputs["weight"]}
age = {inputs["age"]}
gender = "{inputs["gender"]}"
activity_level = "{inputs["activity_level"]}"
allergies = {inputs["allergies"]}
conditions = {inputs["conditions"]}
goal = "{inputs["goal"]}"

1. 위 정보를 기반으로 calculate_tdee(height, weight, age, gender, activity_level)를 호출해 TDEE를 계산하세요.
2. TDEE 기준으로 아침 25%, 점심 40%, 저녁 35% 비율의 일주일 식단을 구성하세요.
3. 알러지와 질환에 맞지 않는 식품은 제외하고, 부족한 영양소는 대체 식품으로 보완하세요.
4. 결과는 아래 JSON 형식으로 출력하세요:

{format_instructions}
""")
])

format_instructions = f"결과는 아래 JSON 형식으로 출력하세요:\n```json\n{format_instructions}\n```"


messages = prompt_template.format_prompt(**inputs,format_instructions=format_instructions).to_messages()

raw_output = agent.run(messages)

print(raw_output)


parsed = output_parser.parse(raw_output)
weekly_menu = parsed["weekly_menu"]
# print(json.dumps(weekly_menu, ensure_ascii=False, indent=2))
