DROP TABLE weekly_report CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE weekly_report;


CREATE TABLE weekly_report (
    report_id         NUMBER(10)     PRIMARY KEY,      -- 리포트 고유 번호 (시퀀스)
    member_uuid       NUMBER(10)     NOT NULL,         -- 사용자 FK
    report_name       VARCHAR(100)   NOT NULL,         -- 리포트 이름
    period_start      DATE           NOT NULL,         -- 리포트 분석 시작일 (월요일)
    period_end        DATE           NOT NULL,         -- 리포트 분석 종료일 (일요일)
    summary_text      VARCHAR2(2000),                  -- 종합 분석 결과 요약 (AI, 자연어)
    goal_score        NUMBER(3),                       -- 목표달성률 (예: 87)
    kcal_goal         NUMBER(5),                       -- 추천 총 섭취칼로리
    kcal_actual       NUMBER(5),                       -- 실제 섭취칼로리
    protein_goal      NUMBER(5),                       -- 추천 총 단백질
    protein_actual    NUMBER(5),                       -- 실제 단백질
    fat_goal          NUMBER(5),                       -- 추천 총 지방
    fat_actual        NUMBER(5),                       -- 실제 지방
    carb_goal         NUMBER(5),                       -- 추천 총 탄수화물
    carb_actual       NUMBER(5),                       -- 실제 탄수화물
    exercise_goal     NUMBER(5),                       -- 추천 운동량(분,칼로리)
    exercise_actual   NUMBER(5),                       -- 실제 운동량
    feedback_json     CLOB,                            -- (선택) 상세 AI 피드백(JSON, 필요시)
    raw_result_json   CLOB,                            -- 원본 데이터 저장
    created_at        TIMESTAMP      DEFAULT SYSDATE,  -- 생성시각
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
);

DROP SEQUENCE weekly_report_seq;

CREATE SEQUENCE weekly_report_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지



COMMENT ON TABLE weekly_report IS '회원별 주간 종합 리포트 테이블';

COMMENT ON COLUMN weekly_report.report_id IS '리포트 고유 번호(PK, 시퀀스)';
COMMENT ON COLUMN weekly_report.member_uuid IS '회원 고유 번호(FK)';
COMMENT ON COLUMN weekly_report.report_name IS '리포트 이름';
COMMENT ON COLUMN weekly_report.period_start IS '리포트 분석 시작일(주간)';
COMMENT ON COLUMN weekly_report.period_end IS '리포트 분석 종료일(주간)';
COMMENT ON COLUMN weekly_report.summary_text IS 'AI 및 자연어 종합 분석 결과';
COMMENT ON COLUMN weekly_report.goal_score IS '목표 달성률(%)';
COMMENT ON COLUMN weekly_report.kcal_goal IS '주간 권장 섭취 칼로리';
COMMENT ON COLUMN weekly_report.kcal_actual IS '주간 실제 섭취 칼로리';
COMMENT ON COLUMN weekly_report.protein_goal IS '주간 권장 단백질';
COMMENT ON COLUMN weekly_report.protein_actual IS '주간 실제 단백질';
COMMENT ON COLUMN weekly_report.fat_goal IS '주간 권장 지방';
COMMENT ON COLUMN weekly_report.fat_actual IS '주간 실제 지방';
COMMENT ON COLUMN weekly_report.carb_goal IS '주간 권장 탄수화물';
COMMENT ON COLUMN weekly_report.carb_actual IS '주간 실제 탄수화물';
COMMENT ON COLUMN weekly_report.exercise_goal IS '주간 권장 운동량(분/칼로리)';
COMMENT ON COLUMN weekly_report.exercise_actual IS '주간 실제 운동량';
COMMENT ON COLUMN weekly_report.feedback_json IS 'AI 피드백 상세(JSON, CLOB)';
COMMENT ON COLUMN weekly_report.raw_result_json IS '원본 데이터 JSON';
COMMENT ON COLUMN weekly_report.created_at IS '생성일시';



commit;