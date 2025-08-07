DROP TABLE mms_images CASCADE CONSTRAINTS; -- 자식 무시하고 삭제 가능
DROP TABLE mms_images;


CREATE TABLE mms_images (
    image_id     NUMBER(7)      PRIMARY KEY,           -- 이미지 고유 ID (시퀀스 사용 추천)
    staff_uuid   NUMBER(7)      NOT NULL,           -- 이미지를 생성/등록한 관리자 UUID
    file_name    VARCHAR2(200)  NOT NULL,           -- 저장된 이미지 파일명
    file_path    VARCHAR2(500)  NOT NULL,           -- 서버에 저장된 이미지 경로
    description  VARCHAR2(500)  NULL,               -- 프롬프트 또는 이미지 설명
    create_at    DATE           DEFAULT SYSDATE,     -- 생성일시
    FOREIGN KEY (staff_uuid) REFERENCES staff (staff_uuid)
);


DROP SEQUENCE mms_images_seq;

CREATE SEQUENCE mms_images_seq
    START WITH 1                -- 시작 번호
    INCREMENT BY 1            -- 증가값
    MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
    CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지



COMMENT ON TABLE mms_images IS 'MMS 전송용 AI 생성 이미지 정보 테이블';

COMMENT ON COLUMN mms_images.image_id    IS '이미지 고유 ID (시퀀스 사용)';
COMMENT ON COLUMN mms_images.staff_uuid  IS '관리자 계정 UUID';
COMMENT ON COLUMN mms_images.file_name   IS '파일명 (예: 20240721121530_153.jpg)';
COMMENT ON COLUMN mms_images.file_path   IS '저장된 이미지 파일의 전체 경로';
COMMENT ON COLUMN mms_images.description IS '이미지 생성 프롬프트 또는 설명';
COMMENT ON COLUMN mms_images.create_at   IS '이미지 생성일시';