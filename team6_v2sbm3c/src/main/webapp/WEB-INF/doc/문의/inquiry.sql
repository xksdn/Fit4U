DROP TABLE inquiry CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE inquiry;



CREATE TABLE inquiry (
   inquiry_id         NUMBER(10)     PRIMARY KEY,      -- 리포트 고유 번호 (시퀀스)
   member_uuid        NUMBER         NOT NULL,           -- 회원 FK
   title              VARCHAR2(200)  NOT NULL,
   content            VARCHAR2(2000) NOT NULL,
   status             VARCHAR2(20)   DEFAULT '대기',  -- '대기', '완료' 등
   category           VARCHAR2(50),
   created_at         DATE           DEFAULT SYSDATE,  -- 생성시각
   is_deleted         CHAR(1)        DEFAULT 'N',
   FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
);


DROP SEQUENCE inquiry_seq;

CREATE SEQUENCE inquiry_seq
    START WITH 1                -- 시작 번호
    INCREMENT BY 1            -- 증가값
    MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
    CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지


COMMENT ON TABLE inquiry IS '1:1 문의(고객센터, QnA 등)';
COMMENT ON COLUMN inquiry.inquiry_id IS '문의 고유 번호 (시퀀스)';
COMMENT ON COLUMN inquiry.member_uuid IS '문의 작성 회원 (member 테이블 PK)';
COMMENT ON COLUMN inquiry.title IS '문의 제목';
COMMENT ON COLUMN inquiry.content IS '문의 내용';
COMMENT ON COLUMN inquiry.status IS '상태 (대기/완료 등)';
COMMENT ON COLUMN inquiry.category IS '문의 분류 (예: 결제, 회원정보, 기타)';
COMMENT ON COLUMN inquiry.created_at IS '문의 등록 시각';
COMMENT ON COLUMN inquiry.is_deleted IS '삭제 여부 (N:정상, Y:삭제)';






DROP TABLE inquiry_answer CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE inquiry_answer;


CREATE TABLE inquiry_answer (
    answer_id     NUMBER(7) PRIMARY KEY,
    inquiry_id    NUMBER(7) NOT NULL,               -- 문의 PK(FK)
    staff_uuid    NUMBER(7) NOT NULL,               -- 답변자(관리자) FK
    answer        VARCHAR2(2000) NOT NULL,       -- 답변 내용
    answered_at   DATE DEFAULT SYSDATE,          -- 답변 등록일
    is_deleted    CHAR(1) DEFAULT 'N',
    FOREIGN KEY (inquiry_id) REFERENCES inquiry (inquiry_id),
    FOREIGN KEY (staff_uuid) REFERENCES staff (staff_uuid)
);


DROP SEQUENCE inquiry_answer_seq;

CREATE SEQUENCE inquiry_answer_seq
    START WITH 1                -- 시작 번호
    INCREMENT BY 1            -- 증가값
    MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
    CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지


COMMENT ON TABLE inquiry_answer IS '1:1 문의 답변 테이블';
COMMENT ON COLUMN inquiry_answer.answer_id IS '답변 고유 번호 (시퀀스)';
COMMENT ON COLUMN inquiry_answer.inquiry_id IS '문의 번호 (inquiry 테이블 PK, FK)';
COMMENT ON COLUMN inquiry_answer.staff_uuid IS '답변 관리자 계정 (staff 테이블 PK, FK)';
COMMENT ON COLUMN inquiry_answer.answer IS '답변 내용';
COMMENT ON COLUMN inquiry_answer.answered_at IS '답변 등록 시각';
COMMENT ON COLUMN inquiry_answer.is_deleted IS '삭제 여부 (N:정상, Y:삭제)';



commit;

SELECT * FROM v$locked_object;

SELECT s.sid, s.serial#, s.username, l.*
FROM v$session s, v$lock l
WHERE s.sid = l.sid;

ALTER SYSTEM KILL SESSION '280,659' IMMEDIATE;
