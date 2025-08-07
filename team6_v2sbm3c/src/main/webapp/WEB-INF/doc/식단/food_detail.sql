DROP TABLE food_detail CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE food_detail;


CREATE TABLE food_detail (
    fdetail_id      NUMBER(7)       NOT NULL PRIMARY KEY,
    food_id         NUMBER(7)       NOT NULL,
    fday            NUMBER(7)       NOT NULL,
    food_type       VARCHAR2(10)    NOT NULL,
    food_list       VARCHAR2(200)   NOT NULL,
    meal_calorie    NUMBER(10)      NOT NULL,
    meal_carb NUMBER(10),
    meal_protein NUMBER(10),
    meal_fat NUMBER(10),
    FOREIGN KEY (food_id) REFERENCES food (food_id)
)



COMMENT ON TABLE food_detail is '식단 디테일';
COMMENT ON COLUMN food_detail.fdetail_id is '식단 디테일 번호';
COMMENT ON COLUMN food_detail.food_id is '식단 번호';
COMMENT ON COLUMN food_detail.fday is '요일 - 1~7 월~일';
COMMENT ON COLUMN food_detail.food_type is '식사 종류 - 아침, 점심, 저녁, 간식';
COMMENT ON COLUMN food_detail.food_list is '음식 리스트 - 닭가슴살, 고구마 등';
COMMENT ON COLUMN food_detail.meal_calorie is '해당 끼니 칼로리';
COMMENT ON COLUMN food_detail.meal_carb is '해당 끼니 탄수화물';
COMMENT ON COLUMN food_detail.meal_protein is '해당 끼니 단백질';
COMMENT ON COLUMN food_detail.meal_fat is '해당 끼니 지방';


DROP SEQUENCE food_detail_seq;

CREATE SEQUENCE food_detail_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지
  
  
ALTER TABLE food_detail
ADD (meal_carb NUMBER(10), meal_protein NUMBER(10), meal_fat NUMBER(10));
