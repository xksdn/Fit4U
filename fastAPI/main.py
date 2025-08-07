import os
import re
import math
import uvicorn
import tool
import apitool
import SQL.chatSQL as chatsql
import foodapitool
import json
from json import JSONDecodeError 
from typing import List, Dict

from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware

from dotenv import load_dotenv
from fastapi.responses import JSONResponse

from llama_index.core import StorageContext, load_index_from_storage

from PSO_SA_Optimizer import PSO_SA_Optimizer


from langchain.schema import HumanMessage, SystemMessage
from langchain.prompts import ChatPromptTemplate
from langchain.output_parsers.structured import ResponseSchema, StructuredOutputParser
from langchain_core.output_parsers import StrOutputParser 
from langchain_core.messages import HumanMessage, SystemMessage
from langchain.agents import initialize_agent, AgentType
from langchain_openai import ChatOpenAI
from langchain.tools import tool
from langchain.prompts import PromptTemplate
from langchain_core.exceptions import OutputParserException

from nutritionix import Nutritionix
import requests
import retriever
import food_fastAPI_main
import exerciseAPITool
import weekly_report
import tool

import traceback


translator_llm = ChatOpenAI(model="gpt-4.1", temperature=0)

llm = ChatOpenAI(model="gpt-4o-mini", temperature=0) # Key는 환경 변수 자동 인식, OPENAI_API_KEY


nix = Nutritionix(
    app_id=os.getenv('NIX_APP_ID'),
    api_key=os.getenv('NIX_APP_KEY')
    )


app = FastAPI()

dotenv_path = './env.txt'
load_dotenv(dotenv_path)

SpringBoot_FastAPI_KEY = os.getenv('SpringBoot_FastAPI_KEY')
dir_path = './storage/chatai_storage'

## 라마 인덱스
storage_context = StorageContext.from_defaults(persist_dir=dir_path) # /openai/llama_index/storage 폴더 생성
index = load_index_from_storage(storage_context)

# 쿼리 엔진 생성
query_engine = index.as_query_engine()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # ★ 모든IP 허용
    allow_credentials=True,
    allow_methods=["*"],     # 필요에 따라 ["GET","POST"] 등으로 제한 가능
    allow_headers=["*"],     # 필요에 따라 ["Authorization","Content-Type"] 등으로 제한 가능
)

### 함수 블록 시작 ###

# nutrionix 와 통신 후 데이터를 가져와서 {음식명 : {받아온 정보를 가공}} 형태로 리턴
def make_food_info_list(foodNameList) :
    
    
    # num_seervings = (몇)인분을 의미 하기 때문에 2인분 이면 칼로리가 1/2로 계산되어야함(음식 하나를 2명에서 먹겠다는 뜻)
    food_info_dict = {value: foodapitool.food_to_nutrients_info(food_name=value, num_servings=Num_To_Reciprocal_Num(foodNameList["res"][value]))["foods"][0] for value in foodNameList["res"]}
    print("food_in_dict : ", food_info_dict)

    return food_info_dict

# 역수를 리턴, 2 -> 1/2 리턴
def Num_To_Reciprocal_Num(num) :
    
    if num == 0:
        raise ValueError("0은 허용되지 않습니다.")

    inverse = 1 / num
    
    return round(inverse, 1)


### 함수 블록 종료 ###


@app.get("/")  # http://localhost:8000
def hello():
    return {"hello": " FIT4U "}


@app.post('/analysis_foodPicture')
async def analysisPicture_proc(request : Request) :
 
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
        )
    
    try:
        # 키 검증
        if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
            return JSONResponse(
                status_code=401,
                content={"error": "정상적이지 않은 접근입니다."}
            )     
                
        image_path = data['image_path']
    
        if not (image_path):
            return JSONResponse(
                status_code=422,
                content={"error": "필수 파라미터가 누락되었습니다.", 
                         "required": ["image_path"]}
            )   
        
        content = foodapitool.read_image_from_url(image_path).choices[0].message.content
        
        print("not cleaned content : ", content)
        
        content = foodapitool.remove_json_block_markers(content)
        
        content = json.loads(content)
    
        food_info_list = make_food_info_list(content)
        
        return food_info_list
    
    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
        
    
@app.post("/sendmessage_llama")
async def chatbot_proc(request : Request):
    
    print("pasaed 001")
    
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
        )
    
    try:
        # 키 검증
        if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
            return JSONResponse(
                status_code=401,
                content={"error": "정상적이지 않은 접근입니다."}
            )     
                
        if not (data["message_id"]):
            return JSONResponse(
                status_code=422,
                content={"error": "필수 파라미터가 누락되었습니다.", 
                         "required": ["message_id"]}
            )   
            
        print("pasaed 002")
        
        message_info = chatsql.select_message_from_message_id_q(data["message_id"])
        
        print("pasaed 003")
        
        chatsql.insert_faq_message_send_q(data["message_id"], data["faq_chat_id"], "MEMBER")
        chatsql.increase_faq_chat_message_count_q(data["faq_chat_id"])
        
        print("pasaed 004")
        message_text_content = message_info["message_content"]
        
        response =  query_engine.query(message_text_content)
        
        print("type(response) : ", type(response))
        print("type(response) : ", str(response))
        
        inserted_message_id = chatsql.insert_message_q(str(response), "TEXT", 100)
        
        print("inserted_message_id : " , inserted_message_id[0])
        print("passed")
        
        return inserted_message_id[0]
            
             

    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
    
@app.post("/sendmessage_langchain")
async def chat_endpoint(request: Request):
    
    
    print("request" ,request)
    
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
        )
    
    if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
        return JSONResponse(
            status_code=401,
            content={"error": "정상적이지 않은 접근입니다."}
        )
        
    content_type = data["content_type"]
    
    if not content_type:
        return JSONResponse(
            status_code=422,
            content={
                "error": "필수 파라미터가 누락되었습니다.",
                "required": ["type"]
            }
        )
    
    trainer_chat_id = data["trainer_chat_id"]
    message_id = data["message_id"]
    
    message_info = chatsql.select_message_from_message_id_q(message_id)
    message_content = message_info["message_content"]
    
    
    #성공적으로 메세지가 왔음을 암시
    chatsql.insert_message_send_q(message_id, trainer_chat_id)
    chatsql.increase_trainer_chat_message_count_q(trainer_chat_id)
    
    print("trainer_chat_id : ", trainer_chat_id)
    print("message_id : ", message_id)
    
    
    if(content_type.upper() == "TEXT") :
        inserted_messsage_id = tool.generateResponseFromTextMessage(message_content, trainer_chat_id)
        print("inserted_messsage_id : ", inserted_messsage_id)
    
    else :
        print("else passed")
        
    
    return inserted_messsage_id[0]

@app.post("/generateChatTitle")
async def generateChatTitle_proc(request: Request) :
    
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
    
        chat_title = generateChatTitleFromContent(data["content"])
        
        return chat_title
            
            
    except Exception as e:
        traceback.print_exc()
        return JSONResponse(
            status_code = 500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
        
def generateChatTitleFromContent(content):
    prompt = f"""
    
    다음 헬스 상담 대화 내용을 기반으로 깔끔한 한 줄 채팅방 제목을 만들어 주세요.
    내용:
    \"\"\"
    {content}
    \"\"\"

    반드시 아래의 JSON 형식으로만 출력해 주세요:
    {{
        "title": "<생성된 제목>"
    }}
    """
    response = tool.answer(
        role="너는 간결한 헬스 트레이너 채팅방 제목 생성기야.",
        prompt=prompt,
        format="json",
        output="json"
    )
    
    return response["title"]        

@app.post("/generateTitleAndContentFromPrompt")
async def generate_title_content_proc(request: Request):
    print('-> generate_title_content_proc 호출됨')
    
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
        )

    try:
        # 키 검증
        if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
            return JSONResponse(
                status_code=401,
                content={"error": "정상적이지 않은 접근입니다."}
            )
        
        prompt_text = data.get("prompt", "").strip()
        if not prompt_text:
            return JSONResponse(status_code=400, content={"error": "prompt 값이 비어있습니다."})

        # 스키마 정의
        response_schemas = [
            ResponseSchema(name="title", description="생성된 제목"),
            ResponseSchema(name="content", description="본문 메시지 내용")
        ]
        output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
        format_instructions = output_parser.get_format_instructions()

        # 프롬프트 템플릿
        prompt = PromptTemplate.from_template(
            "{system}\n"
            "다음 프롬프트 내용을 바탕으로 마케팅 메시지를 만들어줘.\n"
            "아래 형식을 지켜줘.\n\n"
            "프롬프트: {prompt}\n\n"
            "{format_instructions}"
        )

        inputs = {
            "system": "너는 마케팅 전문가야.",
            "prompt": prompt_text,
            "format_instructions": format_instructions
        }

        pipeline = prompt | llm | output_parser

        for attempt in range(3):
            try:
                result = pipeline.invoke(inputs)
                break
            except OutputParserException as e:
                if attempt < 2:
                    continue
                else:
                    raise

        print("-> 생성 결과:", result)
        return result

    except Exception as e:
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )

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

        result = food_fastAPI_main.generate_weekly_meal_plan(data)
        # print("-> result: ", result)
        
        return result
    
    except Exception as e:
        traceback.print_exc()
        return JSONResponse(
            status_code = 500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )

@app.post("/emotion")
async def emotion_proc(request: Request):
    print('-> emotion_proc 호출됨')
  
    # 1) JSON 파싱 에러 처리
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
        # content = data['content']
        print("-> data: ", data)
        
        content = data['content']
        content = apitool.remove_empty_lines(content)

        # 2) 출력 스키마 & 파서 설정
        response_schemas = [
            ResponseSchema(name="res", description="{'res': 1 또는 0}")
        ]
        output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
        format_instructions = output_parser.get_format_instructions()

        # 3) PromptTemplate 정의
        prompt = PromptTemplate.from_template(
            "{system}\n"
            "아래 게시글의 내용이 부정적인지 긍정적인지 알려줘, 출력은 JSON 형태로 처리해줘(긍정: 1, 부정: 0).\n\n{content}.\n\n"
            "{format_instructions}"
        )

        inputs = {
            "system": "너는 게시글 긍정, 부정 판단 시스템이야",
            "content": content,
            "format_instructions": format_instructions
        }

        # (디버깅용) 실제 프롬프트 문자열 확인
        # rendered = prompt.format(**inputs)
        # print("-> prompt:", rendered)

        # 4) 파이프라인 실행 & 결과 출력 (Prompt → LLM → Parser)
        pipeline = prompt | llm | output_parser

        for attempt in range(3): # 0 ~ 2
            try:
                result = pipeline.invoke(inputs)
                break
            except (OutputParserException) as e:
                if attempt < 2:
                    continue
                else:
                    raise # 에러 출력
        
        print('-> result: ', result)
        
        return result
    
    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )        

@app.post("/summary")
async def summary_proc(request: Request):
    print('-> summary_proc 호출됨')
    
    # 1) JSON 파싱 에러 처리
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
        content = data['content']
        content = apitool.remove_empty_lines(content)

        # 2) 출력 스키마 & 파서 설정
        response_schemas = [
            ResponseSchema(name="res", description="{'res': 요약된 문장}")
        ]
        output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
        format_instructions = output_parser.get_format_instructions()

        # 3) PromptTemplate 정의
        prompt = PromptTemplate.from_template(
            "{system}\n"
            "아래 문장을 100자 이내로 한글로 요약해줘.\n\n{content}.\n\n"
            "{format_instructions}"
        )

        inputs = {
            "system": "너는 요약 시스템이야",
            "content": content,
            "format_instructions": format_instructions
        }

        # (디버깅용) 실제 프롬프트 문자열 확인
        # rendered = prompt.format(**inputs)
        # print("-> prompt:", rendered)

        # 4) 파이프라인(체인) 구성 및 실행
        pipeline = prompt | llm | output_parser
        result = pipeline.invoke(inputs)

        for attempt in range(3): # 0 ~ 2
            try:
                result = pipeline.invoke(inputs)
                break
            except (OutputParserException) as e:
                if attempt < 2:
                    continue
                else:
                    raise # 에러 출력
                
        print("-> result:", result)
        
        return result
    
    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
    
    
    
@app.post("/report")
async def report_proc(request: Request):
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

        result = weekly_report.weekly_report(data)
        # print("-> result: ", result)
        
        return result
    
    except Exception as e:
        traceback.print_exc()
        return JSONResponse(
            status_code = 500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
        

@app.post('/member_img')
async def member_img_proc(request: Request):
        # 1) JSON 파싱 에러 처리
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
        )
    
    try:
        # 키 검증
        if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
            return JSONResponse(
                status_code=401,
                content={"error": "정상적이지 않은 접근입니다."}
            )
    
        # 필수 필드 검증
        prompt = data.get("prompt")
        print('-> prompt:', prompt)

        if os.path.exists('/kd/deploy/mms/generated_image') == False:
            os.mkdir('/kd/deploy/mms/generated_image')

        file_name = apitool.imggen(prompt, save_dir='/kd/deploy/mms/generated_image')


        print("file name : " , file_name)
        
        return file_name # json 형식 출력
    
    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
        

@app.post("/translateTitleAndContentFromEmail")
async def translateText_proc(request: Request):
    print('-> translateTitleAndContentFromEmail 호출됨')
  
    # 1) JSON 파싱 에러 처리
    try:
        data = await request.json()
    except Exception as e:
        return JSONResponse(
            status_code=400,
            content={"error": "유효하지 않은 JSON입니다.", "detail": str(e)}
        )

    # 2) 본 처리 및 일반 예외 처리
    try:
        if data.get("SpringBoot_FastAPI_KEY") != SpringBoot_FastAPI_KEY:
            return JSONResponse(
                status_code=401,
                content={"error": "정상적이지 않은 접근입니다."}
            )

        title = data.get("title", "")
        content = data.get("content", "")
        target_language = data.get("language", "영어")  # 기본값 영어

        if not title and not content:
            return JSONResponse(
                status_code=400,
                content={"error": "title 또는 content 중 하나는 필수입니다."}
            )

        # 출력 파서
        response_schemas = [
            ResponseSchema(name="title", description="번역된 제목"),
            ResponseSchema(name="content", description="번역된 본문"),
        ]
        output_parser = StructuredOutputParser.from_response_schemas(response_schemas)
        format_instructions = output_parser.get_format_instructions()

        prompt = PromptTemplate.from_template(
            "{system}\n"
            "다음 글의 제목과 본문을 {language}로 자연스럽게 번역해줘.\n\n"
            "제목: {title}\n"
            "본문: {content}\n\n"
            "{format_instructions}"
        )

        inputs = {
            "system": "너는 다국어 번역 시스템이야.",
            "language": target_language,
            "title": title,
            "content": content,
            "format_instructions": format_instructions
        }

        pipeline = prompt | llm | output_parser

        for attempt in range(3):
            try:
                result = pipeline.invoke(inputs)
                break
            except OutputParserException as e:
                if attempt < 2:
                    continue
                else:
                    raise

        print("-> 번역 결과:", result)

        return JSONResponse(
            status_code=200,
            content=result
        )

    except Exception as e:
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )     
     

@app.post("/routine")
async def routine_proc(request: Request):
    print('-> routine_proc 호출됨')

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
            
            
        tdee, change_tdee, spec = exerciseAPITool.calculate_tdee(user_info, period)
        
        #2) 루틴 생성    
        routine1 = exerciseAPITool.generate_routine_by_goal(user_info, tdee, change_tdee, spec, can)
        
        routine2 = exerciseAPITool.refine_routine_by_diff(user_info, routine1, diff, tdee, change_tdee, spec, can)
        
        routine3 = exerciseAPITool.refine_routine_by_health_conditions(user_info, routine2)
        
        routine4 = exerciseAPITool.add_kcal_to_routine(routine3, user_info["weight"])
          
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
    # main.py 파일명:app 변수
    # host="0.0.0.0": 접속 가능 컴퓨터
    # reload=True: 소스 변경시 자동 재시작
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
    
'''
activate ai
python main.py
'''