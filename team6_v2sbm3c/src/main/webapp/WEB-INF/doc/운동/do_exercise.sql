DROP TABLE exercise;

DROP TABLE exercise CASCADE CONSTRAINTS;

CREATE TABLE exercise(
    routine_id    NUMBER(7)         NOT NULL,
    member_uuid   NUMBER(7)         NOT NULL,
    routine_name  VARCHAR2(50)      NOT NULL,
    goal          VARCHAR2(20)      NOT NULL,
    goal_weight   NUMBER(7, 2)         NOT NULL,
    edate         DATE              NOT NULL,
    diff          VARCHAR2(10)         NOT NULL,
    period        NUMBER(3)         NOT NULL,
    activity_level VARCHAR2(20)     NOT NULL,
    can         VARCHAR2(10)        NOT NULL,
    tdee          NUMBER(7, 2)         NOT NULL,
    avg_kcal      NUMBER(7, 2)         NOT NULL,
    PRIMARY KEY (routine_id),
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
)
commit;
ALTER TABLE exercise MODIFY routine_name VARCHAR2(50);
ALTER TABLE exercise MODIFY tdee        NUMBER(7, 2);
ALTER TABLE exercise MODIFY avg_kcal    NUMBER(7, 2);

ALTER TABLE exercise
ADD (activity_level VARCHAR2(20) NOT NULL);

ALTER TABLE exercise
ADD (can VARCHAR2(10) NOT NULL);

COMMENT ON TABLE exercise is '운동 이행';
COMMENT ON COLUMN exercise.routine_id is '루틴번호';
COMMENT ON COLUMN exercise.member_uuid is '유저ID';
COMMENT ON COLUMN exercise.routine_name is '루틴명';
COMMENT ON COLUMN exercise.goal is '목표';
COMMENT ON COLUMN exercise.edate is '등록일';
COMMENT ON COLUMN exercise.diff is '난이도';
COMMENT ON COLUMN exercise.tdee is '기초대사량';
COMMENT ON COLUMN exercise.avg_kcal is '일 평균 소모 칼로리';

DROP SEQUENCE exercise_seq;

CREATE SEQUENCE exercise_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지
  
  
SELECT COUNT(*) AS routine_count, MAX(edate) AS recent_edate
FROM exercise
WHERE member_uuid = 21;