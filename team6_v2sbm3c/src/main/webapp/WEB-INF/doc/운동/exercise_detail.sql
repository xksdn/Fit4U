DROP TABLE exercise_detail;

DROP TABLE exercise_detail CASCADE CONSTRAINTS;

CREATE TABLE exercise_detail(
    exercise_id     NUMBER(7)         NOT NULL,
    routine_id      NUMBER(7)         NOT NULL,
    exercise_name   VARCHAR2(100)         NOT NULL,
    set_cnt         NUMBER(10)         NOT NULL,
    cnt             NUMBER(10)        NOT NULL,
    unit            VARCHAR2(7)       NOT NULL,
    kcal            NUMBER(7, 2)           NOT NULL,
    ex_youtube      VARCHAR2(100)     NULL,
    ex_days         NUMBER(5)         NOT NULL,
    PRIMARY KEY (exercise_id),
    FOREIGN KEY (routine_id) REFERENCES exercise (routine_id)
)
commit;
ALTER TABLE exercise_detail MODIFY kcal NUMBER(7, 2);
ALTER TABLE exercise_detail MODIFY tdee        NUMBER(7, 2);
ALTER TABLE exercise_detail MODIFY avg_kcal    NUMBER(7, 2);

COMMENT ON TABLE exercise_detail is '운동 이행';
COMMENT ON COLUMN exercise_detail.exercise_id is '운동id';
COMMENT ON COLUMN exercise_detail.routine_id is '루틴 id';
COMMENT ON COLUMN exercise_detail.exercise_name is '운동명';
COMMENT ON COLUMN exercise_detail.unit is '단위';
COMMENT ON COLUMN exercise_detail.set_cnt is '세트수';
COMMENT ON COLUMN exercise_detail.cnt is '실행수';
COMMENT ON COLUMN exercise_detail.ex_youtube is '유튜브 주소';
COMMENT ON COLUMN exercise_detail.ex_days is '날짜';

DROP SEQUENCE exercise_detail_seq;

CREATE SEQUENCE exercise_detail_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지