DROP TABLE member_info;

CREATE TABLE member_info (
	member_uuid	NUMBER(7)	NOT NULL,
	realname	VARCHAR(20)	NOT NULL DEFAULT '--',
	age	NUMBER(4)	NOT NULL DEFAULT 0,
	gender	VARCHAR(10)	NOT NULL DEFAULT '남성',
    height NUMBER(5) NOT NULL DEFAULT 0,
	weight	NUMBER(6)	NOT NULL DEFAULT 0,
    file1saved VARCHAR(100) NULL,
    thumb1 VARCHAR(100) NULL,
    size1 NUMBER(10) NULL,
	health_conditions	VARCHAR(500)	NULL,
	diet_conditions	VARCHAR(500)	NULL
);

ALTER TABLE member_info ADD CONSTRAINT PK_MEMBER_INFO PRIMARY KEY (
	member_uuid
);

ALTER TABLE member_info ADD CONSTRAINT FK_member_TO_member_info_1 FOREIGN KEY (
	member_uuid
)
REFERENCES member (
	member_uuid
);




DROP SEQUENCE member_info_seq ;

CREATE SEQUENCE member_info_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지
 
 
 1. 등록
INSERT INTO member_info(member_uuid, realname, age, gender, height,
                  weight, file1saved, thumb1, size1, health_conditions, diet_conditions)
VALUES (1, '유은재', 29, 'male', 175, 75, 
        null, null, '무릎 관절이 안좋음', '다 잘먹음');
        
INSERT INTO member_info(member_uuid, realname, age, gender, height,
                  weight, profile_photo, file1saved, thumb1, size1, health_conditions, diet_conditions)
VALUES (21, '유저', 25, 'male', 180, 70, 
        null, null, null, '허리 디스크가 있음', '사과, 체리 알러지');
        
 



 
 2. 목록
SELECT member_uuid, realname, age, gender, height,
                  weight, file1saved, thumb1, size1, health_conditions, diet_conditions
FROM member_info
ORDER BY member_uuid ASC ;
 
 3. 조회
SELECT member_uuid, realname, age, gender, height,
                  weight, file1saved, thumb1, size1, health_conditions, diet_conditions
FROM member_info
WHERE member_uuid = 1 ;

SELECT member_uuid, realname, age, gender, height,
                  weight, file1saved, thumb1, size1, health_conditions, diet_conditions
FROM member_info
WHERE gender = 'male' ;
 
 4. 수정
UPDATE member_info
SET realname='유은재', age = 29, gender = 'male', height=180, weight = 70, 
    file1saved ='', thumb1='', size1=0,
    health_conditions='무릎 관절이 안좋아요', diet_conditions = '다 잘먹어요'
WHERE member_uuid = 1 ;
 
 
 5. 삭제
 
DELETE 
FROM member_info
WHERE member_uuid = 3;
 
COMMIT;


 
 