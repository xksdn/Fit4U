
DROP TABLE MENU

CREATE TABLE MENU (
    MENU_ID          NUMBER(10) PRIMARY KEY,        -- 메뉴 고유 번호
    MENU_NAME        VARCHAR2(100) NOT NULL,    -- 메뉴 이름
    MENU_PATH        VARCHAR2(255) NOT NULL,    -- 메뉴 URL 또는 경로
    PARENT_MENU_ID   NUMBER(10)        NULL,        -- 상위 메뉴 (NULL 가능)
    MENU_RDATE       DATE DEFAULT SYSDATE      -- 생성 일자
);

DROP SEQUENCE menu_seq;

CREATE SEQUENCE menu_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지












DROP TABLE MEMBER_TRACKING_LOG

CREATE TABLE MEMBER_TRACKING_LOG (
    TRACKING_ID      NUMBER PRIMARY KEY,                 -- 고유 ID
    LOGIN_LOG_ID      NUMBER(7) NOT NULL,                 -- 유저 식별자
    MENU_ID          NUMBER NOT NULL,                    -- 어떤 메뉴
    ACCESSED_AT      DATE DEFAULT SYSDATE NOT NULL,      -- 접근 시간
    EXITED_AT        DATE                 NULL,          -- 종료 시간
    FOREIGN KEY (LOGIN_LOG_ID) REFERENCES MEMBER_LOGIN_LOG (LOGIN_LOG_ID),
    FOREIGN KEY (MENU_ID)     REFERENCES MENU (MENU_ID)
    );