import retriever
import cx_Oracle
import os
from dotenv import load_dotenv

dotenv_path = './env.txt'
load_dotenv(dotenv_path)

team6oracleConnection = os.getenv('team6oracleConnection')

def get_ai_response(messages, similarity_docs):    
    response = retriever.document_chain.stream({
        "messages": messages, # 전체 메시지
        "context": similarity_docs # 유사도 검색된 문장
    })

    for chunk in response:
        yield chunk            

def insert_message_q(content, message_content_type, message_token_use):
    """
    message 테이블에 메세지를 insert하고 삽입된 message_id를 반환하는 함수
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()

    sql = '''
    INSERT INTO MESSAGE(
      MESSAGE_ID, 
      MESSAGE_CONTENT, 
      MESSAGE_RDATE, 
      MESSAGE_CONTENT_TYPE, 
      MESSAGE_TOKEN_USE
    )
    VALUES (
      message_seq.nextval,
      :message_content,
      SYSDATE,
      :message_content_type,
      :message_token_use
    )
    RETURNING MESSAGE_ID INTO :message_id
    '''

    # OUT 파라미터용 변수 생성
    message_id = cursor.var(int)

    cursor.execute(sql, {
        'message_content': content,
        'message_content_type': message_content_type,
        'message_token_use': message_token_use,
        'message_id': message_id
    })

    conn.commit()
    inserted_message_id = message_id.getvalue()
    conn.close()

    return inserted_message_id

    
    
def insert_message_send_q(message_id,  trainer_chat_id, sender_type='MEMBER'):
    """
    message_send 테이블에 메시지 전송 기록을 insert하는 함수.
    
    :param message_id: message(message_id) FK, NOT NULL
    :param trainer_chat_session_id: trainer_chat_session(trainer_chat_id) FK, NULL 가능
    :param faq_chat_id: faq_chat_session(faq_chat_id) FK, NULL 가능
    :param sender_type: 'USER' 고정, 보내진 것이 확인 되었을 때만 insert 해야 하기 때문에 AI 메세지는 FASTAPI측에서
    :INSERT 될 수 없음
    """

    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()
    
    print("team6oracleConnection" , team6oracleConnection)

    sql = '''
    INSERT INTO message_send (
        message_send_id,
        message_id,
        trainer_chat_id,
        message_send_rdate,
        message_sender_type
    )
    VALUES (
        message_send_seq.nextval,
        :message_id,
        :trainer_chat_id,
        SYSDATE,
        :message_sender_type
    )
    '''

    cursor.execute(sql, {
        'message_id': message_id,
        'trainer_chat_id': trainer_chat_id,
        'message_sender_type': sender_type
    })

    conn.commit()
    conn.close()
    
def select_trainer_id_from_trainer_chat_id_q(trainer_chat_id):
    """
    trainer_chat_session 테이블의 트레이너의 id(FK)를 알기 위한 함수
    :param trainer_chat_id: trainer_chat_session(trainer_chat_id) PK, NOT NULL
    :return trainer_id: Trainer(trainer_id) PK, trainer_chat_session(trainer_id) FK, NOT NULL
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()
    
    
    sql = '''
    SELECT trainer_id
    FROM trainer_chat_session
    WHERE trainer_chat_id = :trainer_chat_id
    '''
    
    cursor.execute(sql, {
        'trainer_chat_id': trainer_chat_id
    })
    
    result = cursor.fetchone()
    
    trainer_id = result[0] if result else None
    
    cursor.close()
    conn.close()
    
    return trainer_id


def select_member_uuid_from_trainer_chat_id_q(trainer_chat_id)  :
    
    """
    trainer_chat_session 테이블의 트레이너의 id(FK)를 알기 위한 함수
    :param trainer_chat_id: trainer_chat_session(trainer_chat_id) PK, NOT NULL
    :return member_uuid: Member(member_uuid) PK, trainer_chat_session(member_uuid) FK, NOT NULL
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()

    
    sql = '''
    SELECT member_uuid
    FROM trainer_chat_session
    WHERE trainer_chat_id = :trainer_chat_id
    '''
    
    cursor.execute(sql, {
        'trainer_chat_id': trainer_chat_id
    })
    
    result = cursor.fetchone()
    
    member_uuid = result[0] if result else None
    
    cursor.close()
    conn.close()
    
    return member_uuid


def increase_trainer_chat_message_count_q(trainer_chat_id: int):
    """
    trainer_chat_session의 trainer_chat_count를 1 증가시키는 함수
    :param trainer_chat_id: trainer_chat_session(trainer_chat_id) PK, NOT NULL
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()

    sql = '''
    UPDATE trainer_chat_session
    SET trainer_chat_count = trainer_chat_count + 1
    WHERE trainer_chat_id = :trainer_chat_id
    '''

    cursor.execute(sql, {'trainer_chat_id': trainer_chat_id})
    conn.commit()

    cursor.close()
    conn.close()
    
def increase_faq_chat_message_count_q(faq_chat_id: int):
    """
    faq_chat_session 의 컬럼 faq_chat_count 을 1 증가시키는 함수
    :param faq_chat_id: faq_chat_session(faq_chat_id) PK, NOT NULL
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()

    sql = '''
    UPDATE faq_chat_session
    SET faq_chat_count = faq_chat_count + 1
    WHERE faq_chat_id = :faq_chat_id
    '''

    cursor.execute(sql, {'faq_chat_id': faq_chat_id})
    conn.commit()

    cursor.close()
    conn.close()    

def select_member_uuid_from_trainer_chat_id_q(trainer_chat_id)  :
    
    """
    trainer_chat_session 테이블의 트레이너의 id(FK)를 알기 위한 함수
    :param trainer_chat_id: trainer_chat_session(trainer_chat_id) PK, NOT NULL
    :return member_uuid: Member(member_uuid) PK, trainer_chat_session(member_uuid) FK, NOT NULL
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()

    
    sql = '''
    SELECT member_uuid
    FROM trainer_chat_session
    WHERE trainer_chat_id = :trainer_chat_id
    '''
    
    cursor.execute(sql, {
        'trainer_chat_id': trainer_chat_id
    })
    
    result = cursor.fetchone()
    
    member_uuid = result[0] if result else None
    
    cursor.close()
    conn.close()
    
    return member_uuid

def select_food_routine_info_from_member_uuid (member_uuid):
    conn = None
    cursor = None

    try:
        conn = cx_Oracle.connect(team6oracleConnection)
        cursor = conn.cursor()

        # 1) member_uuid 기준 루틴 조회
        sql_food = """
        SELECT food_id, member_uuid, food_name, food_goal, daily_calorie_goal, food_date
        FROM food
        WHERE member_uuid = :member_uuid
        """
        cursor.execute(sql_food, {"member_uuid": member_uuid})

        columns_food = [col[0].upper() for col in cursor.description]
        food_rows = []

        for row in cursor.fetchall():
            mapped_row = {}
            for col, val in zip(columns_food, row):
                if val is None or (isinstance(val, str) and val.strip() == ''):
                    mapped_row[col] = "NO_DATA"
                else:
                    mapped_row[col] = val

            # 2) food_id 기준으로 food_detail 가져오기
            sql_detail = """
            SELECT fdetail_id, food_id, fday, food_type, food_list,
                   meal_calorie, meal_carb, meal_protein, meal_fat
            FROM food_detail
            WHERE food_id = :food_id
            """
            cursor.execute(sql_detail, {"food_id": mapped_row["FOOD_ID"]})

            columns_detail = [col[0].upper() for col in cursor.description]
            detail_rows = []

            for drow in cursor.fetchall():
                detail_mapped = {}
                for dcol, dval in zip(columns_detail, drow):
                    if dval is None or (isinstance(dval, str) and dval.strip() == ''):
                        detail_mapped[dcol] = "NO_DATA"
                    else:
                        detail_mapped[dcol] = dval
                detail_rows.append(detail_mapped)

            mapped_row["FOOD_DETAIL_LIST"] = detail_rows  # 루틴별 상세 식단 리스트 포함
            food_rows.append(mapped_row)

        if not food_rows:
            return [{
                "is_exist": True,
                "data": "no_food_data"
            }]

        return [{
            "is_exist": True,
            "data": food_rows
        }]

    except cx_Oracle.DatabaseError as e:
        error, = e.args
        print(f"Database error: {error.message}")
        return [{
            "is_exist": False,
            "data": None
        }]

    finally:
        if cursor:
            cursor.close()
        if conn:
            conn.close()
            
def select_message_from_message_id_q(message_id):
    """
    message 테이블에서 특정 message_id에 해당하는 메시지 정보를 조회하는 함수
    :param message_id: message 테이블의 기본키(PK), NOT NULL
    :return: message 정보가 담긴 딕셔너리 또는 None
    """
    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()

    sql = '''
    SELECT message_id, message_content, message_rdate,
           message_content_type, message_token_use
    FROM message
    WHERE message_id = :message_id
    '''

    cursor.execute(sql, {'message_id': message_id})
    result = cursor.fetchone()

    message_data = None
    
    if result:
        message_data = {
            'message_id': result[0],
            'message_content': result[1],
            'message_rdate': result[2],
            'message_content_type': result[3],
            'message_token_use': result[4]
        }

    cursor.close()
    conn.close()

    return message_data
            

def insert_faq_message_send_q(message_id, faq_chat_id, sender_type='MEMBER'):
    """
    message_send 테이블에 메시지 전송 기록을 insert하는 함수 (FAQ 세션 기반).
    
    :param message_id: message(message_id) FK, NOT NULL
    :param faq_chat_id: faq_chat_session(faq_chat_id) FK, NULL 가능
    :param sender_type: 'MEMBER' 고정, 사용자 메시지만 기록 (AI 메시지는 FASTAPI 측에서 insert하지 않음)
    """

    conn = cx_Oracle.connect(team6oracleConnection)
    cursor = conn.cursor()
    
    print("team6oracleConnection", team6oracleConnection)

    sql = '''
    INSERT INTO message_send (
        message_send_id,
        message_id,
        faq_chat_id,
        message_send_rdate,
        message_sender_type
    )
    VALUES (
        message_send_seq.nextval,
        :message_id,
        :faq_chat_id,
        SYSDATE,
        :message_sender_type
    )
    '''

    cursor.execute(sql, {
        'message_id': message_id,
        'faq_chat_id': faq_chat_id,
        'message_sender_type': sender_type
    })

    conn.commit()
    conn.close()



    
