----------------------------------------------------------------------------------
-- 메세지 테이블 시작 ---------------------------------------------------------------
DROP TABLE message;

CREATE TABLE message (
    message_id VARCHAR(20) NOT NULL PRIMARY KEY,
    message_content VARCHAR(4000) NOT NULL,
    message_rdate DATE NOT NULL,
    message_content_type VARCHAR(10) DEFAULT 'TEXT' NOT NULL,
    message_token_use NUMBER(10) NOT NULL
);

DROP SEQUENCE message_seq;

CREATE SEQUENCE message_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지
----------------------------------------------------------------------------------
-- 메세지 테이블 종료 --------------------------------------------------------------


----------------------------------------------------------------------------------
-- 메세지 전송 테이블 시작 ----------------------------------------------------------
DROP TABLE message_send;

CREATE TABLE message_send (
    message_send_id NUMBER(7)   NOT NULL,
    message_id NUMBER(7)        NOT NULL,
    trainer_chat_session_id NUMBER(10),
    faq_chat_id NUMBER(10),
    message_send_rdate DATE DEFAULT SYSDATE NOT NULL,
    message_sender_type VARCHAR(10) DEFAULT 'USER' NOT NULL,

    CONSTRAINT pk_message_send PRIMARY KEY (message_send_id),
    CONSTRAINT fk_message_send_message_id FOREIGN KEY (message_id) REFERENCES message (message_id),
    CONSTRAINT fk_message_send_chat_session_id FOREIGN KEY (trainer_chat_session_id) REFERENCES trainer_chat_session (trainer_chat_id),
    CONSTRAINT fk_message_send_faq_chat_id FOREIGN KEY (faq_chat_id) REFERENCES faq_chat_session (faq_chat_id)
);

DROP SEQUENCE message_send_seq;

CREATE SEQUENCE message_send_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지

----------------------------------------------------------------------------------
-- 메세지 전송 테이블 종료 ----------------------------------------------------------

commit;

DROP TABLE FAQ_chat_session;

CREATE TABLE FAQ_chat_session (
    faq_chat_id NUMBER(10) NOT NULL,
    ip_id NUMBER(10) NOT NULL,
    member_uuid NUMBER(7),
    faq_chat_rdate DATE NOT NULL,
    faq_chat_count NUMBER(10) DEFAULT 0 NOT NULL,
    
    
    CONSTRAINT PK_FAQ_CHAT_SESSION PRIMARY KEY (faq_chat_id),
    CONSTRAINT FK_FAQ_CHAT_SESSION_IP_ID FOREIGN KEY (ip_id) REFERENCES JOIN_IP (ip_id),
    CONSTRAINT FK_FAQ_CHAT_SESSION_MEMBER_UUID FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
);


DROP SEQUENCE FAQ_chat_session_seq;

CREATE SEQUENCE FAQ_chat_session_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지

-- 트레이너 채팅 세션 -------------------------------------------------------------------
---------------------------------------------------------------------------------------
DROP TABLE trainer_chat_session;

CREATE TABLE trainer_chat_session (
    trinaer_chat_id NUMBER(10) NOT NULL,
    member_uuid number(7) NOT NULL,
    trainer_id number(10) NOT NULL,
    trainer_chat_title VARCHAR(100) NOT NULL,
    trainer_chat_session_rdate DATE NOT NULL,
    trainer_chat_count NUMBER(10) DEFAULT 0 NOT NULL,
    trainer_chat_seq NUMBER(10) NOT NULL,
    trainer_chat_good VARCHAR(1) DEFAULT 'N' NOT NULL,
    trainer_chat_visible VARCHAR(1) DEFAULT 'Y' NOT NULL,
    
    CONSTRAINT pk_trainer_chat_session PRIMARY KEY (trinaer_chat_id),
    
    -- 예시 FK 추가 (실제 테이블명/컬럼명에 맞춰 수정 가능)
    CONSTRAINT fk_trainer_chat_session_member_uuid FOREIGN KEY (member_uuid) REFERENCES member (member_uuid),
    CONSTRAINT fk_trainer_chat_session_trainer_id FOREIGN KEY (trainer_id) REFERENCES Trainer (trainer_id)
);

COMMENT ON COLUMN trainer_chat_session.trainer_chat_visible IS '사용자 삭제 요청 시 실제 삭제가 아닌 visible=''N'' 으로 변경';

DROP SEQUENCE trainer_chat_session_seq;

CREATE SEQUENCE trainer_chat_session_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지
---------------------------------------------------------------------------------------
-- 트레이너 채팅 세션 종료 ---------------------------------------------------------------

DROP TABLE Trainer;

CREATE TABLE Trainer (
    trainer_id number(10) NOT NULL,
    trainer_name VARCHAR(100) NOT NULL,
    trainer_speech_type VARCHAR(100) NOT NULL,
    trainer_language VARCHAR(10) DEFAULT 'KR' NOT NULL,
    trainer_image_path VARCHAR(255),
    trainer_tts VARCHAR(255),
    trainer_age NUMBER(5) DEFAULT 25 NOT NULL,
    trainer_gender VARCHAR(20) DEFAULT 'MAN' NOT NULL,
    trainer_token_limit NUMBER(5) DEFAULT 1000 NOT NULL,

    CONSTRAINT pk_trainer PRIMARY KEY (trainer_id)
);

DROP SEQUENCE Trainer_seq;

CREATE SEQUENCE Trainer_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지


---------------------------------------------------------------------------------------
-- 빠른 질문 시작 ---------------------------------------------------------------

CREATE TABLE TRAINER_QUICK_QUESTION (
    QUICK_QUESTION_ID        NUMBER             NOT NULL, 
    TRAINER_CHAT_ID          NUMBER             NOT NULL,              
    QUICK_QUESTION_CONTENT   VARCHAR2(200)      NOT NULL,                   -- 질문 내용
    CREATED_AT               DATE               DEFAULT SYSDATE,            -- 생성일시
    UPDATED_AT               DATE,                                          -- 수정일시
    IS_visible               CHAR(1)            DEFAULT 'Y' , 

    CONSTRAINT pk_TRAINER_QUICK_QUESTION              PRIMARY KEY (QUICK_QUESTION_ID),
    CONSTRAINT fk_TRAINER_QUICK_QUESTION_TRAINER_CHAT FOREIGN KEY (TRAINER_CHAT_ID) REFERENCES trainer_chat_session (TRAINER_CHAT_ID)
);

DROP SEQUENCE TRAINER_QUICK_QUESTION_SEQ;

CREATE SEQUENCE TRAINER_QUICK_QUESTION_SEQ
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지

---------------------------------------------------------------------------------------
-- 빠른 질문 종료 ---------------------------------------------------------------

commit;




