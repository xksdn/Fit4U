DROP TABLE notice;

CREATE TABLE notice (
	notice_uuid	NUMBER(20)		NOT NULL,
	staff_uuid	NUMBER(7)		NOT NULL,
	notice_title	VARCHAR(50)		NOT NULL,
	notice_content	VARCHAR(1000)		NULL,
    rdate VARCHAR(50) NOT NULL
);

ALTER TABLE notice ADD CONSTRAINT PK_notice PRIMARY KEY (
	notice_uuid
);

ALTER TABLE notice ADD CONSTRAINT FK_staff_TO_notice_1 FOREIGN KEY (
	staff_uuid
)
REFERENCES staff (
	staff_uuid
);

DROP SEQUENCE notice_seq;

CREATE SEQUENCE notice_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지

1. 등록
INSERT INTO notice (notice_uuid, staff_uuid, notice_title, notice_content, rdate)
VALUES (notice_seq.nextval, 3, '공지사항 테스트', '테스트용 공지사항 작성입니다', sysdate)

2. 목록
SELECT notice_uuid, staff_uuid, notice_title, notice_content, rdate
FROM notice
ORDER BY notice_uuid DESC

3. 조회
SELECT notice_uuid, staff_uuid, notice_title, notice_content, rdate
FROM notice
WHERE notice_uuid = 3

3-1. 검색
SELECT notice_uuid, staff_uuid, notice_title, notice_content, rdate
FROM notice
WHERE (UPPER(title) LIKE '%'||UPPER(#{word})||'%'

4. 수정
UPDATE notice
SET notice_title='공지사항 테스트2', notice_content ='테스트용 공지사항 작성입니다2', 
    rdate='2025-07-26'
WHERE notice_uuid = 1


5. 삭제
DELETE
FROM notice
WHERE notice_uuid = 2

