# tool.py 모듈
import requests # web 접속
from PIL import Image # 파이썬 이미지 처리
from io import BytesIO # byte 입출력
import matplotlib.pyplot as plt # 이미지 출력
from openai import OpenAI
from datetime import datetime
import random
import os
import sys
import base64
import json
import cx_Oracle
from dotenv import load_dotenv
from langchain_openai import ChatOpenAI
from langchain_core.messages import SystemMessage, HumanMessage, AIMessage
import retriever
from SQL import chatSQL
from langchain.chat_models import ChatOpenAI
from langchain.prompts import PromptTemplate
from langchain.chains import LLMChain

# import openai  # 0.28.0
from openai import OpenAI

# openai.api_key='키를 직접 지정하는 경우(권장 아님)' 
# os.environ['OPENAI_API_KEY'] = '키를 직접 지정하는 경우(권장 아님)'

client = OpenAI(
  api_key=os.getenv('OPENAI_API_KEY')
)

dotenv_path = './env.txt'
load_dotenv(dotenv_path)

team6oracleConnection = os.getenv('team6oracleConnection')


# OpenAI API 사용함수
# role: GPT 역활  예) 너는 문화 해설가야
# prompt: 질문 메시지
# format='': 출력 세부 형식, 파라미터 전달이 안되면 아무 값도 사용하지 않는다는 선언
# llm='gpt-4.1-nano'
# output='json': 출력 형식
def answer(role, prompt, format='json', llm='gpt-4.1-nano', output='json'):
    
    if output.lower() == 'json': # 출력 형식이 json인 경우
      response = client.chat.completions.create(
          model=llm,
          messages=[
              {
                  'role': 'system',
                  'content': role
              },
              {
                  'role': 'user',
                  'content': prompt + '\n\n출력 형식(json): ' + format
              }
          ],
          n=1,             # 응답수, 다양한 응답 생성 가능
          max_tokens=1000, # 응답 생성시 최대 1000개의 단어 사용
          temperature=0,   # 창의적인 응답여부, 값이 클수록 확률에 기반한 창의적인 응답이 생성됨
          response_format= { "type":"json_object" }
      )
    else: # 출력 형식이 json이 아닌 경우
      response = client.chat.completions.create(
          model=llm,
          messages=[
              {
                  'role': 'system',
                  'content': role
              },
              {
                  'role': 'user',
                  'content': prompt
              }
          ],
          n=1,             # 응답수, 다양한 응답 생성 가능
          max_tokens=1000, # 응답 생성시 최대 1000개의 단어 사용
          temperature=0    # 창의적인 응답여부, 값이 클수록 확률에 기반한 창의적인 응답이 생성됨
      )
   
    return json.loads(response.choices[0].message.content) # str -> json
  
# 문자열을 줄바꿈 기준으로 분리하여, 빈 라인을 제거하고, 문장들로 이루어진 리스트 생성
def remove_empty_lines(text):
    lines = [line for line in text.splitlines() if line.strip()]
    # print('-> lines:', lines)
    # print('-' * 80)
    # 문장들을 다시 합쳐서 하나의 문자열로 반환
    result = '\n'.join(lines)
    return result
  
# DBMS connection 생성
# def connection():
#     conn = cx_Oracle.connect('kd/69017000@3.34.236.207:1521/XE')
#     cursor = conn.cursor() # SQL 실행 객체 생성
   
#     return conn, cursor

# save_dir: 생성된 이미지 저장 폴더
def imggen(prompt, model="dall-e-3", size="1024x1024", quality="standard", save_dir='./static/storage'):
    response = client.images.generate(
        prompt=prompt,
        model=model,
        size=size,
        quality=quality
    )

    image_url = response.data[0].url
    print(image_url)

        # URL에서 이미지를 가져옴
    response = requests.get(image_url)

    # # 응답이 성공적인지 확인 / 디버깅 시 사용
    # if response.status_code == 200:
    #         # 이미지 데이터를 바이트로 읽어옴
    #         image_data = Image.open(BytesIO(response.content))

    #         # 이미지 표시
    #         plt.imshow(image_data)
    #         plt.axis('off')  # 축을 표시하지 않도록 설정
    #         # plt.show()
    # else:
    #         print("이미지를 가져오는데 문제가 발생했습니다.")
            
    
    # 이미지 저장
    # --------------------------------------------------------------------------------------
    # 현재 시간을 가져옴
    now = datetime.now()

    # '년월일시분초' 형식의 문자열 생성
    date_time_string = now.strftime("%Y%m%d%H%M%S")

    # 1부터 1000까지의 난수 생성
    random_number = random.randint(1, 1000)

    if os.path.exists(save_dir) == False:
        os.mkdir(save_dir)

    # 파일명 생성 (년월일시분초_난수.txt 형식)
    file_name = f"{save_dir}/{date_time_string}_{random_number}.jpg"

    # 응답이 성공적인지 확인
    if response.status_code == 200:
        # 이미지 데이터를 파일로 저장
        with open(file_name, "wb") as file:
            file.write(response.content)
        print("이미지가 성공적으로 저장되었습니다.")
    else:
        print("이미지를 가져오는데 문제가 발생했습니다.")
        
    return file_name # 생성되어 저장된 파일명 리턴
	
 
def imggen_gpt(prompt, model="gpt-image-1", size="1024x1024", quality="medium", save_dir='./static/storage'):
    response = client.images.generate(
        prompt=prompt,
        model=model,
        size=size,
        quality=quality,
    )
    
    image_base64 = response.data[0].b64_json
    image_bytes = base64.b64decode(image_base64)
    
    # 이미지 저장
    # --------------------------------------------------------------------------------------
    # 현재 시간을 가져옴
    now = datetime.now()

    # '년월일시분초' 형식의 문자열 생성
    date_time_string = now.strftime("%Y%m%d%H%M%S")

    # 1부터 1000까지의 난수 생성
    random_number = random.randint(1, 1000)

    if os.path.exists(save_dir) == False: # 폴더 없으면 폴더 생성
        os.mkdir(save_dir)

    # 파일명 생성 (년월일시분초_난수.txt 형식)
    file_name = f"{save_dir}/{date_time_string}_{random_number}.jpg"
   
    # 이미지 저장    
    with open(file_name, "wb") as f:
      f.write(image_bytes)

    # 이미지 출력 / 디버깅 시 사용
    # image_data = Image.open(file_name)  # 이미지 데이터를 바이트로 읽어옴

    # plt.imshow(image_data)  # 이미지 표시
    # plt.axis('off')  # 축을 표시하지 않도록 설정
    # # plt.show()
        
    return file_name # 생성되어 저장된 파일명 리턴
	
 # image -> text
def encode_image(image_path):
  with open(image_path, "rb") as image_file:
    return base64.b64encode(image_file.read()).decode('utf-8')



def image_analysis(image_path, prompt="Please extract a list of distinct objects or attributes present in the image and then provide a detailed analysis of the image."):
    """
    Uses GPT-4o Vision to analyze an image and returns:
    {
        "Attributes present in the image": [...],
        "Detailed analysis of the image": "..."
    }
    in English.
    """
    with open(image_path, "rb") as f:
        encoded_image = encode_image(image_path)

    system_prompt = (
        "You are an assistant that precisely analyzes images and summarizes them in JSON format. "
        "Always respond in the following exact JSON structure:\n"
        "{\n"
        "\"image_Attributes\": [\"attribute1\", \"attribute2\", ...],\n"
        "\"image_Detail\": \"detailed analysis\"\n"
        "}"
    )

    response = client.chat.completions.create(
        model="gpt-4o-preview",
        messages=[
            {
                "role": "system",
                "content": system_prompt
            },
            {
                "role": "user",
                "content": [
                    {
                        "type": "text",
                        "text": prompt
                    },
                    {
                        "type": "image_url",
                        "image_url": {
                            "url": f"data:image/jpeg;base64,{encoded_image}"
                        }
                    }
                ]
            }
        ]
    )

    result_text = response.choices[0].message.content.strip()

    # Attempt to parse as JSON
    try:
        # Remove ```json or ``` if wrapped
        if result_text.startswith("```json"):
            result_text = result_text[7:-3].strip()
        elif result_text.startswith("```"):
            result_text = result_text[3:-3].strip()

        result_json = json.loads(result_text)
        return result_json
    
    except Exception as e:
        # Return raw output on parsing failure
        return {"error": "JSON parsing failed", "raw_output": result_text, "detail": str(e)}
    
    

def generateResponseFromTextMessage(content, trainer_chat_id):
    try:
        member_uuid = chatSQL.select_member_uuid_from_trainer_chat_id_q(trainer_chat_id)
        trainer_id = chatSQL.select_trainer_id_from_trainer_chat_id_q(trainer_chat_id)
        
        # 1️⃣ 유저 및 트레이너 정보 가져오기
        member_info_data = getMemberInfo(member_uuid)
        
        print("member_info_data : ", member_info_data)
        
        trainer_info_data = getTrainerInfo(trainer_id)
        
        print("trainer_info_data : " , trainer_info_data)
        
        if not member_info_data[0]["is_exist"]:
            raise Exception("회원 정보가 존재하지 않습니다.")
        if not trainer_info_data[0]["is_exist"]:
            raise Exception("트레이너 정보가 존재하지 않습니다.")
        
        member_info_dict = member_info_data[0]["data"]
        trainer_info_dict = trainer_info_data[0]["data"]

        # 2️⃣ 해당 trainer_chat_id 
        message_history_data = getMessageHistory(trainer_chat_id)
        if message_history_data[0]["is_exist"]:
            messages_history = message_history_data[0]["data"]
        else:
            messages_history = []

        # 3️⃣ 메시지 세션 초기화
        messages = [
            SystemMessage(f"너는 헬스 트레이너 챗봇이며, 회원 정보: {member_info_dict}, 트레이너 정보: {trainer_info_dict} 를 참고해 맞춤 응답을 제공해야 한다."),
            AIMessage("안녕하세요, 무엇을 도와 드릴까요?")
        ]

        # 4️⃣ 기존 히스토리를 메시지로 포함 (필요시, 최근 3개만 사용 가능)
        for history in messages_history[-20:]:
            messages.append(HumanMessage(history["MESSAGE_CONTENT"]))

        # 5️⃣ 사용자 입력 추가
        messages.append(HumanMessage(content))

        # 6️⃣ Query Augmentation
        augmented_query = retriever.query_augmentation_chain.invoke({
            "messages": messages,
            "query": content,
        })
        print("-> augmented_query:\t", augmented_query)

        # 7️⃣ 유사 문서 검색
        similarity_docs = retriever.retriever.invoke(f"{content}\n{augmented_query}")
        print("-> similarity_docs:", similarity_docs)

        # 8️⃣ AI 응답 생성
        response_generator = get_ai_response(messages, similarity_docs)
        result = ""
        for chunk in response_generator:
            result += chunk

        # 9️⃣ 메시지 세션에 AI 응답 추가
        messages.append(AIMessage(result))

        # 🔟 DB 대화 로그 저장
        print("result : " , result)
        inserted_messsage_id = chatSQL.insert_message_q(result, "TEXT", 100)

        # ⓫ 최종 응답 반환
        return inserted_messsage_id

    except Exception as e:
        print(f"generateResponseFromTextMessage error: {str(e)}")
        return "⚠️ 응답 생성 중 오류가 발생했습니다. 관리자에게 문의해 주세요."
    
    


def getMemberInfo(member_uuid):
    conn = None
    cursor = None

    try:
        conn = cx_Oracle.connect(team6oracleConnection)
        cursor = conn.cursor()

        sql = """
        SELECT realname, age, gender, height, weight, health_conditions, diet_conditions
        FROM member_info
        WHERE member_uuid = :member_uuid
        """
        cursor.execute(sql, {"member_uuid": member_uuid})

        columns = [col[0].upper() for col in cursor.description]
        rows = []

        for row in cursor.fetchall():
            mapped_row = {}
            for col, val in zip(columns, row):
                if val is None or (isinstance(val, str) and val.strip() == ''):
                    mapped_row[col] = "NO_DATA"
                else:
                    mapped_row[col] = val
            rows.append(mapped_row)

        if not rows:
            # 데이터 없을 때 일관된 형태로 반환
            return [{
                "is_exist": True,
                "data": "no_member_info_data"
            }]

        # 데이터 있을 때 첫 row만 반환 (단일 사용자 정보 기준)
        return [{
            "is_exist": True,
            "data": rows[0]
        }]

    except cx_Oracle.DatabaseError as e:
        error, = e.args
        print(f"Database error: {error.message}")
        # 예외 발생 시 일관된 형태로 반환
        return [{
            "is_exist": False,
            "data": None
        }]

    finally:
        if cursor:
            cursor.close()
        if conn:
            conn.close()
            
         
def getTrainerInfo(trainer_id):
    conn = None
    cursor = None

    try:
        conn = cx_Oracle.connect(team6oracleConnection)
        cursor = conn.cursor()

        sql = """
        SELECT trainer_id, trainer_name, trainer_speech_type, trainer_language, trainer_image_path,
               trainer_tts, trainer_age, trainer_gender, trainer_token_limit
        FROM Trainer
        WHERE trainer_id = :trainer_id
        """
        cursor.execute(sql, {"trainer_id": trainer_id})

        columns = [col[0].upper() for col in cursor.description]
        rows = []

        for row in cursor.fetchall():
            mapped_row = {}
            for col, val in zip(columns, row):
                if val is None or (isinstance(val, str) and val.strip() == ''):
                    mapped_row[col] = "NO_DATA"
                else:
                    mapped_row[col] = val
            rows.append(mapped_row)

        if not rows:
            # 데이터 없을 때 일관된 형태로 반환
            return [{
                "is_exist": False,
                "data": "no_trainer_info_data"
            }]

        # 데이터 있을 때 첫 row만 반환 (단일 트레이너 기준)
        return [{
            "is_exist": True,
            "data": rows[0]
        }]

    except cx_Oracle.DatabaseError as e:
        error, = e.args
        print(f"Database error: {error.message}")
        # 예외 발생 시 일관된 형태로 반환
        return [{
            "is_exist": False,
            "data": error.message
        }]

    finally:
        if cursor:
            cursor.close()
        if conn:
            conn.close()            
            
def getMessageHistory(trainer_chat_id):
    conn = None
    cursor = None

    try:
        conn = cx_Oracle.connect(team6oracleConnection)
        cursor = conn.cursor()

        sql = """
        SELECT 
            m.message_content,
            m.message_rdate
        FROM message_send ms
        JOIN message m ON ms.message_id = m.message_id
        WHERE ms.trainer_chat_id = :trainer_chat_id
        ORDER BY m.message_rdate ASC
        """

        cursor.execute(sql, {"trainer_chat_id": trainer_chat_id})

        columns = [col[0].upper() for col in cursor.description]
        rows = []

        for row in cursor.fetchall():
            mapped_row = {}
            for col, val in zip(columns, row):
                if val is None or (isinstance(val, str) and val.strip() == ''):
                    mapped_row[col] = "NO_DATA"
                else:
                    mapped_row[col] = val
            rows.append(mapped_row)

        if not rows:
            # 데이터 없을 때 일관된 형태로 반환
            return [{
                "is_exist": False,
                "data": "no_message_data"
            }]

        # 데이터 있을 때 메시지 리스트 반환
        return [{
            "is_exist": True,
            "data": rows
        }]

    except cx_Oracle.DatabaseError as e:
        error, = e.args
        print(f"Database error: {error.message}")
        # 예외 발생 시 일관된 형태로 반환
        return [{
            "is_exist": False,
            "data": None
        }]

    finally:
        if cursor:
            cursor.close()
        if conn:
            conn.close()
            
# 프롬프트를 실행하는 Chain 1을 이용한 답변 요청
def get_ai_response(messages, similarity_docs):    
    response = retriever.document_chain.stream({
        "messages": messages, # 전체 메시지
        "context": similarity_docs # 유사도 검색된 문장
    })

    for chunk in response:
        yield chunk            


def generate_title_and_content(prompt_text: str) -> dict:
    # 1. LLM 설정 (OpenAI 사용)
    llm = ChatOpenAI(temperature=0.7, model="gpt-4")

    # 2. 프롬프트 템플릿 설정
    prompt_template = PromptTemplate(
        input_variables=["input"],
        template="""
        다음은 마케팅 메시지를 생성하는 작업입니다.
        아래의 프롬프트 내용을 바탕으로 적절한 **제목**과 **본문 메시지**를 생성해 주세요.
        
        프롬프트: {input}

        결과 형식:
        제목: [제목 내용]
        내용: [본문 메시지 내용]
        """
    )

    # 3. LangChain 체인 생성
    chain = LLMChain(llm=llm, prompt=prompt_template)

    # 4. 실행
    result = chain.run({"input": prompt_text})

    # 5. 결과 파싱
    lines = result.strip().split("\n")
    title = ""
    content = ""
    for line in lines:
        if line.startswith("제목:"):
            title = line.replace("제목:", "").strip()
        elif line.startswith("내용:"):
            content = line.replace("내용:", "").strip()

    return {"title": title, "content": content}
                        
            


    
    


    
