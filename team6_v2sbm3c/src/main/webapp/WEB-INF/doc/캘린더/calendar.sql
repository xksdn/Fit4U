DROP TABLE calendar CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE calendar;


CREATE TABLE calendar (
  cal_id        NUMBER(15)    NOT NULL PRIMARY KEY,
  member_uuid   NUMBER(7)     NOT NULL,
  routine_id   NUMBER(7)     NOT NULL,
  food_id       NUMBER(7)     NOT NULL,
  cal_date      DATE        NOT NULL,
  cal_title     VARCHAR2(40)  NOT NULL,
  ex_note       VARCHAR2(500),
  food_note     VARCHAR2(500),
  FOREIGN KEY (member_uuid) REFERENCES member (member_uuid),
  FOREIGN KEY (routine_id) REFERENCES do_exercise (routine_id),
  FOREIGN KEY (food_id) REFERENCES food (food_id)
);



DROP SEQUENCE calendar_seq;

CREATE SEQUENCE calendar_seq
  START WITH 1
  INCREMENT BY 1
  NOCACHE
  NOCYCLE;
  

COMMENT ON TABLE   calendar            IS '캘린더 테이블';
COMMENT ON COLUMN  calendar.cal_id     IS '캘린더 고유 ID (PK)';
COMMENT ON COLUMN  calendar.member_uuid IS '회원 테이블 PK';
COMMENT ON COLUMN  calendar.routine_id IS '운동 루틴 템플릿 PK';
COMMENT ON COLUMN  calendar.food_id     IS '식단 루틴 템플릿 PK';
COMMENT ON COLUMN  calendar.cal_date    IS '기록 대상 날짜';
COMMENT ON COLUMN  calendar.cal_title   IS '캘린더 메모 제목';
COMMENT ON COLUMN  calendar.ex_note     IS '운동 기록';
COMMENT ON COLUMN  calendar.food_note   IS '식단 기록';



