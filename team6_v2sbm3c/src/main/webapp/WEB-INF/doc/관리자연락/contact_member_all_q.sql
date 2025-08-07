
-- 연락 내용(contact_details) 테이블 시작
-- 기존 테이블 삭제
DROP TABLE contact_details;

-- 테이블 생성 (PK 제약 조건 포함)
CREATE TABLE contact_details (
    contact_details_id             NUMBER(7)        NOT NULL,
    contact_details_title          VARCHAR2(100),
    contact_details_text_content   VARCHAR2(2000), 
    contact_details_file_name      VARCHAR2(200),
    contact_details_file_path      VARCHAR2(200),
    contact_details_text_prompt    VARCHAR2(2000),
    contact_details_image_prompt   VARCHAR2(2000),
    contact_details_preview_url    VARCHAR2(200),
    contact_details_rdate          DATE DEFAULT SYSDATE NOT NULL,
    contact_details_mdate          DATE DEFAULT SYSDATE NOT NULL,
    contact_details_tags           VARCHAR2(200),
    
    CONSTRAINT pk_contact_details PRIMARY KEY (contact_details_id)
);

DROP SEQUENCE contact_details_seq ;

CREATE SEQUENCE contact_details_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지
-- 연락 내용(contact_details) 테이블 종료

-- 전송 테이블 시작

-- 기존 테이블 삭제
DROP TABLE staff_send;

-- 테이블 생성 (제약 조건 포함)
CREATE TABLE staff_send (
  staff_send_id         NUMBER(7)       NOT NULL,
  member_uuid           NUMBER(7)       NOT NULL,
  staff_uuid            NUMBER(7)       NOT NULL,
  contact_details_id    NUMBER(7)       NOT NULL,
  send_rdate            DATE            DEFAULT SYSDATE NOT NULL,
  contact_type          VARCHAR2(20)    NOT NULL, -- email, sms, mms 등

  CONSTRAINT pk_staff_send PRIMARY KEY (staff_send_id),
  CONSTRAINT fk_staff_send_member FOREIGN KEY (member_uuid) REFERENCES member (member_uuid),
  CONSTRAINT fk_staff_send_staff FOREIGN KEY (staff_uuid) REFERENCES staff (staff_uuid),
  CONSTRAINT fk_staff_send_contact FOREIGN KEY (contact_details_id) REFERENCES contact_details (contact_details_id)
);

DROP SEQUENCE staff_send_seq ;

CREATE SEQUENCE staff_send_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지

-- 전송 테이블 종료


