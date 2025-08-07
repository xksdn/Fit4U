DROP TABLE staff_log;

CREATE TABLE staff_log (
	staff_log_uuid	NUMBER(7)	NOT NULL,
	staff_uuid	NUMBER(7)	NOT NULL,
	staff_login_date	DATE	NOT NULL,
	staff_login_ip	VARCHAR(30)	NOT NULL
);

ALTER TABLE staff_log ADD CONSTRAINT PK_STAFF_LOGIN_LOG PRIMARY KEY (
	staff_log_uuid
);

ALTER TABLE staff_log ADD CONSTRAINT FK_staff_TO_staff_log FOREIGN KEY (
	staff_uuid
)
REFERENCES staff (
	staff_uuid
);


DROP SEQUENCE staff_log_seq ;

CREATE SEQUENCE staff_log_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지
 
 




 
 