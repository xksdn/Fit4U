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

import apitool


from langchain.schema import HumanMessage, SystemMessage
from langchain.prompts import ChatPromptTemplate
from langchain.output_parsers.structured import ResponseSchema, StructuredOutputParser
from langchain.agents import initialize_agent, AgentType
from langchain_openai import ChatOpenAI
from langchain.tools import tool
from langchain.prompts import PromptTemplate




llm = ChatOpenAI(model="gpt-4.1", temperature=0, top_p=0)


def weekly_report(data: dict) -> dict:
    
    user_weight = data["weight"]
    data["workout_actual"] = apitool.add_kcal_to_workout_list(data["workout_actual"], user_weight)
    
    
    
    # {"date":"2024-07-08","kcal":550,"protein":28,"carb":80,"fat":9,"exercise":45},
    # {"date":"2024-07-09","kcal":470,"protein":25,"carb":60,"fat":7,"exercise":30}
    def get_weekly_totals(data: dict) -> (dict, dict):
        """
        data: {
        "diet_recommend": [...],  # 7일치, 끼니별 {meal_calorie, meal_carb, ...}
        "diet_actual": [...],
        "workout_recommend": [...], # 7일치, 각 day에 workout_list[{name, kcal, ...}]
        "workout_actual": [...]
        }
        return: (goal_dict, actual_dict)
        # 각 dict: {"kcal":..., "protein":..., "carb":..., "fat":..., "exercise":...}
        """

        def sum_diet(diet_list):
            total = {"kcal":0, "protein":0, "carb":0, "fat":0}
            for day in diet_list:
                for meal in ["breakfast", "lunch", "dinner"]:
                    m = day.get(meal)
                    if m:
                        total["kcal"] += m.get("meal_calorie", 0)
                        total["carb"] += m.get("meal_carb", 0)
                        total["protein"] += m.get("meal_protein", 0)
                        total["fat"] += m.get("meal_fat", 0)
            return total

        def sum_workout(workout_list):
            total_kcal = 0
            for day in workout_list:
                for w in day.get("workout_list", []):
                    total_kcal += w.get("kcal", 0)
            return total_kcal

        # 합계 계산
        diet_goal = sum_diet(data.get("diet_recommend", []))
        diet_actual = sum_diet(data.get("diet_actual", []))
        workout_goal = sum_workout(data.get("workout_recommend", []))
        workout_actual = sum_workout(data.get("workout_actual", []))

        # 반환용 dict
        goal = {
            "kcal": diet_goal["kcal"],
            "protein": diet_goal["protein"],
            "carb": diet_goal["carb"],
            "fat": diet_goal["fat"],
            "exercise": workout_goal,
        }
        actual = {
            "kcal": diet_actual["kcal"],
            "protein": diet_actual["protein"],
            "carb": diet_actual["carb"],
            "fat": diet_actual["fat"],
            "exercise": workout_actual,
        }
        return goal, actual
    
    goal, actual = get_weekly_totals(data)

    
    def compare_goal_vs_actual(goal: dict, actual: dict) -> dict:
        """
        goal, actual: {"kcal":..., "protein":..., "carb":..., "fat":..., "exercise":...}
        return:
            {
                "kcal": {"diff": int, "rate": float},
                "protein": {"diff": int, "rate": float},
                ...
            }
        """
        result = {}
        for k in goal:
            g = goal.get(k, 0)
            a = actual.get(k, 0)
            diff = a - g
            rate = (a / g * 100) if g else 0
            result[k] = {"diff": diff, "rate": round(rate, 1)}
        return result
    
    compare_result = compare_goal_vs_actual(goal, actual)
    
    
    def goal_score(goal: dict, actual: dict) -> int:
        """
        각 항목별 달성률을 가중 평균하여 0~200점의 종합점수로 반환.
        - weights: {"kcal":0.3, "protein":0.2, ...} 없으면 동등 분배
        - 각 항목은 달성률 90~110% 구간은 만점(100), 그 밖은 비례 감점
        
        Args:
            goal (dict): {"kcal":14000,"protein":700,"carb":1750,"fat":245,"exercise":300}
            actual (dict): {"kcal":13400,"protein":620,"carb":1850,"fat":250,"exercise":320}

        Returns:
            int: 97
        """
        
        weights = {"kcal":0.3, "protein":0.15, "carb":0.15, "fat":0.15, "exercise":0.25}
        
        total = 0
        for k in weights:
            g = goal.get(k, 0)
            a = actual.get(k, 0)
            if g > 0:
                ratio = a / g
                # 최적구간 만점
                if 0.9 <= ratio <= 1.1:
                    score = 100
                elif ratio < 0.9:
                    score = int(100 * ratio)  # 부족: 퍼센트만큼 감점
                else: # 초과 감점 (비례)
                    # 예: 110% → 100점, 120% → 90점, 130% → 80점
                    score = max(0, 100 - int((ratio-1.1)*100))
                total += score * weights.get(k, 0)
        return int(total)
    
    score_result = goal_score(goal, actual)
    
    
    def extract_issues_or_pattern(goal: dict, actual: dict) -> list:
        """
        목표(goal), 실제(actual) 값 기반으로 각 항목별 주요 이슈 및 심각도·퍼센트 메시지까지 반환.
        Returns:
            list: ['단백질 부족 (80g, -12.0%, 경고)', ...] 형태의 주요 이슈 메시지 리스트
        """
        def _unit(k):
            if k == "kcal": return "kcal"
            if k in ["protein", "carb", "fat"]: return "g"
            if k == "exercise": return "kcal"
            return ""

        name_map = {
            "kcal": "칼로리",
            "protein": "단백질",
            "carb": "탄수화물",
            "fat": "지방",
            "exercise": "운동"
        }

        issues = []
        for k in goal:
            g = goal.get(k, 0)
            a = actual.get(k, 0)
            if g == 0:
                continue
            diff = a - g
            rate = (diff / g) * 100
            if abs(rate) < 10:
                continue  # ±10% 이내는 무시
            # 심각도 레벨
            if abs(rate) < 20:
                level = "주의"
            elif abs(rate) < 30:
                level = "경고"
            else:
                level = "심각"
            direction = "부족" if rate < 0 else "초과"
            kor_item = name_map.get(k, k)
            msg = f"{kor_item} {direction} ({abs(diff):.1f}{_unit(k)}, {rate:+.1f}%, {level})"
            issues.append(msg)
        return issues
    
    main_issues = extract_issues_or_pattern(goal, actual)

    # 추후 agent 추가 예정
    @tool
    def dummy_tool():
        """이 도구는 호출하지마세요."""
        return ""

    
    
    agent = initialize_agent(
        max_iterations=100,
        tools=[dummy_tool],
        llm=llm,
        agent=AgentType.OPENAI_FUNCTIONS,
        verbose=True,  # 상세 출력 설정
    )
    
    response_schemas = [
        ResponseSchema(name="feedback", description="피드백 리스트"),
        ResponseSchema(name="summary_text", description="분석 결과 한줄 요약"),
        ResponseSchema(name="next_goal", description="다음 주 목표"),
    ]
    output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
    format_instructions = output_parser.get_format_instructions()
    
    
    
    format_example = """
    {
    "feedback": [
        "단백질 섭취를 조금 더 늘려보세요.",
        "탄수화물은 과일/채소로 대체하면 좋아요.",
        "운동 실천이 훌륭합니다! 다음주도 유지하세요."
    ],
    "summary_text": "이번 주 식단과 운동 목표 달성률은 92%입니다. 칼로리와 단백질은 잘 지켰지만, 탄수화물이 다소 초과되었습니다. 운동도 목표 이상으로 잘 실천했어요!",
    "next_goal": "단백질 섭취량을 늘리고, 지방 섭취를 줄이며, 운동량을 대폭 증가시켜 다음 주에는 80점 이상의 목표 달성률을 목표로 하세요!"
    }
    """

    input_data = {
        "기간": f"{data['period_start']} ~ {data['period_end']}",
        "목표_합계": goal,
        "기록_합계": actual,
        "항목별_차이_및_달성률": compare_result,
        "주간_점수": score_result,
        "주요_이슈": main_issues
    }

    prompt_template = ChatPromptTemplate.from_messages(
        [
            SystemMessage(
                content="너는 건강관리 AI 리포트 분석가야. "
                        "아래 정보를 바탕으로 분석해서 피드백, 한줄요약을 반드시 JSON으로 출력해."
                        "분석 결과는 반드시 아래 format_instructions에 나온 영어 key와 JSON 구조만 써서 출력해. "
                        "예: feedback, summary_text. "
                        "예시: \n" + format_example + "\n"
                        "{format_instructions}"
            ),
            HumanMessage(
                content=(
                    "아래 정보를 참고해서 식단·운동 종합 분석 피드백과 요약을 작성하세요.\n\n"
                    f"- 분석기간: {data['period_start']} ~ {data['period_end']}\n"
                    f"- 식단/운동 루틴 합계: {goal}\n"
                    f"- 식단/운동 기록 합계: {actual}\n"
                    f"- 항목별 차이 및 달성률: {compare_result}\n"
                    f"- 주간 점수: {score_result}\n"
                    f"- 주요 이슈: {main_issues}\n\n"
                    "분석 결과는 반드시 아래 format_instructions에 나온 영어 key와 JSON 구조만 써서 출력하세요.\n"
                    "{format_instructions}"
                )
            )
        ]
    )
    
    
    messages = prompt_template.format_prompt(
        input_data=input_data, format_instructions=format_instructions
    ).to_messages()
    
    raw_output = agent.run(messages)
    parsed = output_parser.parse(raw_output)
    
    ## 여기서 결과 JSON을 만들어서 return 해야함.
    
    
    name_map = {
        "kcal": "칼로리",
        "protein": "단백질",
        "carb": "탄수화물",
        "fat": "지방",
        "exercise": "운동"
    }
    score_detail = []
    for k in ["kcal", "protein", "carb", "fat", "exercise"]:
        score_detail.append({
            "item": name_map.get(k, k),
            "goal": goal[k],
            "actual": actual[k],
            "rate": compare_result[k]["rate"]
        })

    # 최종 JSON
    result = {
        "period": f"{data['period_start']} ~ {data['period_end']}",
        "goal_score": score_result,
        "score_detail": score_detail,
        "main_issues": main_issues,
        "feedback": parsed["feedback"],
        "summary_text": parsed["summary_text"],
        "next_goal": parsed["next_goal"]
    }
    
    print("-> result", result)
    
    return result