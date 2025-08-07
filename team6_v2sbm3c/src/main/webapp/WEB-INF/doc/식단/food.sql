DROP TABLE food CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE food;

CREATE TABLE food (
    food_id         NUMBER(7)       NOT NULL PRIMARY KEY,
    member_uuid     NUMBER(7)       NOT NULL,
    food_name       VARCHAR2(50)    NOT NULL,
    food_goal       VARCHAR2(20)    NOT NULL,
    daily_calorie_goal    NUMBER(10)      NOT NULL,
    food_date       DATE            NOT NULL,
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
)


COMMENT ON TABLE food is '식단 헤더';
COMMENT ON COLUMN food.food_id is '식단 번호';
COMMENT ON COLUMN food.member_uuid is '유저 번호';
COMMENT ON COLUMN food.food_name is '식단 이름 - 고단백 식단, 키토 루틴 등';
COMMENT ON COLUMN food.food_goal is '식단 목표 - 감량, 벌크업, 건강식 등';
COMMENT ON COLUMN food.daily_calorie_goal is '1일 목표 칼로리';
COMMENT ON COLUMN food.food_date is '식단 생성일';


DROP SEQUENCE food_seq;

CREATE SEQUENCE food_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지
  
  
  
  ALTER TABLE FOOD MODIFY FOOD_NAME VARCHAR2(50);
