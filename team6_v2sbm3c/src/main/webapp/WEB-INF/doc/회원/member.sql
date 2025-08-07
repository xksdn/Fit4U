DROP TABLE member;

CREATE TABLE member (
	member_uuid	NUMBER(7)	NOT NULL,
	member_id	VARCHAR(15)	NOT NULL,
	nickname	VARCHAR(10)	NOT NULL,
	member_pwd	VARCHAR(100)	NOT NULL,
	email	VARCHAR(25)	NOT NULL,
	phone_num	VARCHAR(15)	NOT NULL,
	member_rdate	DATE	NOT NULL,
    member_toggle   VARCHAR(1) DEFAULT 'Y' NULL,
    ad_agree VARCHAR(1) DEFAULT 'N' NOT NULL
);

ALTER TABLE member ADD CONSTRAINT PK_MEMBER PRIMARY KEY (
	member_uuid
);



CREATE SEQUENCE member_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지
 
 
 1. 등록
INSERT INTO member(member_uuid, member_id, nickname, member_pwd,
                  email, phone_num, member_rdate)
VALUES (member_seq.nextval, 'dbdmswo', '유은재', '1234', 
        'dbdmswo@gmail.com', '010-1234-5678', sysdate);
        
INSERT INTO member(member_uuid, member_id, nickname, member_pwd,
                  email, phone_num, member_rdate)
VALUES (member_seq.nextval, 'rlaenry', '김두교', '1234', 
        'rlaenry@gmail.com', '010-2345-6789', sysdate);
        
 



 
 2. 목록
SELECT member_uuid, member_id, nickname, member_pwd, email, phone_num, member_rdate
FROM member
ORDER BY member_uuid ASC;

    
 2-1.회원 목록 페이징
SELECT member_uuid, member_id, nickname, member_pwd, email, phone_num, member_rdate, r
FROM (
        SELECT member_uuid, member_id, nickname, member_pwd, email, phone_num, member_rdate, rownum as r
        FROM member
        <choose>
          <when test="word == null or word == ''"> <!-- 검색하지 않는 경우 -->
            WHERE 1=1
          </when>
        <otherwise>
            WHERE (UPPER(title) LIKE '%' || UPPER(#{word}) || '%' 
                      OR UPPER(content) LIKE '%' || UPPER(#{word}) || '%' 
                      OR UPPER(word) LIKE '%' || UPPER(#{word}) || '%')
          </otherwise>
        </choose>
        ORDER BY member_uuid ASC;
        )

 
 3. 조회
SELECT member_uuid, member_id, nickname, member_pwd, email, phone_num, member_rdate
FROM member
WHERE member_uuid = 1 ;

SELECT member_uuid, member_id, nickname, member_pwd, email, phone_num, member_rdate
FROM member
WHERE email = 'dbdmswo@gmail.com' ;
 
 4. 수정
UPDATE member
SET nickname = '은재', member_pwd ='1234' , 
    email = 'ejpopo11121@gmail.com', phone_num = '010-0000-1111'
WHERE member_uuid = 1 ;
 
 
 5. 삭제
 
DELETE 
FROM member
WHERE member_uuid = 2;
 
 6. 로그인
SELECT COUNT(member_uuid) as cnt
FROM member
WHERE member_id = 'dbdmswo' AND member_pwd = '1234' ;

 
 