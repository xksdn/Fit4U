import os
import time
import uvicorn
import json
import foodapitool
from werkzeug.utils import secure_filename
from dotenv import load_dotenv
from fastapi import FastAPI, Request, UploadFile, File, Form, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from langchain_openai import ChatOpenAI

from langchain_openai import ChatOpenAI
from langchain_core.messages import SystemMessage, HumanMessage, AIMessage

model = ChatOpenAI(model="gpt-4o-mini")

app = FastAPI()

dotenv_path = './env.txt'
load_dotenv(dotenv_path)

SpringBoot_FastAPI_KEY = os.getenv('SpringBoot_FastAPI_KEY')
llm = ChatOpenAI(model="gpt-4o-mini", temperature=0) # Key는 환경 변수 자동 인식, OPENAI_API_KEY


from llama_index.core import StorageContext, load_index_from_storage

storage_context = StorageContext.from_defaults(persist_dir="C:/kd/ws_java/TEAMPROJECT/fastAPI/storage/chatai_storage") # /openai/llama_index/storage 폴더 생성
index = load_index_from_storage(storage_context)

# 쿼리 엔진 생성
query_engine = index.as_query_engine()

# 확인
print("-> SpringBoot_FastAPI_KEY Loaded key?:", SpringBoot_FastAPI_KEY)

# CORS 설정 (브라우저 스크립트용)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

def remove_empty_lines(text):
    lines = [line for line in text.splitlines() if line.strip()]
    # print('-> lines:', lines)
    # print('-' * 80)
    # 문장들을 다시 합쳐서 하나의 문자열로 반환
    result = '\n'.join(lines)
    return result

def Num_To_Reciprocal_Num(num) :
    if num == 0:
        raise ValueError("0은 허용되지 않습니다.")

    inverse = 1 / num
    
    return round(inverse, 1)

def make_food_info_list(foodNameList) :
    
    # num_seervings = (몇)인분을 의미 하기 때문에 2인분 이면 칼로리가 1/2로 계산되어야함(음식 하나를 2명에서 먹겠다는 뜻)
    food_info_dict = {value: foodapitool.food_to_nutrients_info(food_name=value, num_servings=Num_To_Reciprocal_Num(foodNameList["res"][value]))["foods"][0] for value in foodNameList["res"]}

    return food_info_dict

@app.get("/")
def test():
    return {"resort": "testserver"}

@app.post('/analysis_foodPicture')
async def analysisPicture_proc(request : Request) :
    print("passed")

    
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
        
@app.post("/sendmessage_llama") # http://localhost:5000/chatbot
async def chatbot_proc(request : Request):
    print("sendmessage_llama passed")
    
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
                
        image_path = data['content']
    
        if not (image_path):
            return JSONResponse(
                status_code=422,
                content={"error": "필수 파라미터가 누락되었습니다.", 
                         "required": ["content"]}
            )   
        
        response=  query_engine.query(data["content"])
        
        obj = {
            "res" : response.response
        }
        
        return obj
            
             

    except Exception as e:
        # 내부 서버 오류
        return JSONResponse(
            status_code=500,
            content={"error": "서버 내부 오류가 발생했습니다.", "detail": str(e)}
        )
    



if __name__ == "__main__":
    # uvicorn.run("resort:app", host="121.78.128.17", port=8000, reload=True) # Gabia 할당 불가
    uvicorn.run("chatserver:app", host="0.0.0.0", port=8000, reload=True)
    
    