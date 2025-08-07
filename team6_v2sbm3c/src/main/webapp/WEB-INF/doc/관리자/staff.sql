DROP TABLE  staff;

CREATE TABLE staff (
	staff_uuid	NUMBER(7)	NOT NULL PRIMARY KEY,
	staff_id	VARCHAR(15)	NOT NULL,
	staff_pwd	VARCHAR(20)	NOT NULL,
	staff_rdate	DATE	    NOT NULL,
    staff_level VARCHAR(20) NOT NULL
);

DROP SEQUENCE staff_seq

CREATE SEQUENCE staff_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지
  

DROP TABLE manager;

CREATE TABLE manager (
    manager_id NUMBER(7) NOT NULL PRIMARY KEY,
    staff_uuid NUMBER(7) NOT NULL REFERENCES staff(staff_uuid),
    manager_name VARCHAR(50) NOT NULL,
    manager_phone VARCHAR(100) NOT NULL,
    manager_email VARCHAR(100) NOT NULL,
    manager_status VARCHAR(10) DEFAULT 'ACTIVE' NOT NULL,
    manager_rdate DATE DEFAULT SYSDATE NOT NULL,
    manager_release_date DATE NULL
);

DROP SEQUENCE manager_seq

CREATE SEQUENCE manager_seq
  START WITH 1              -- 시작 번호
  INCREMENT BY 1          -- 증가값
  MAXVALUE 9999999999 -- 최대값: 9999999 --> NUMBER(7) 대응
  CACHE 2                       -- 2번은 메모리에서만 계산
  NOCYCLE;                     -- 다시 1부터 생성되는 것을 방지
  
  
INSERT INTO manager (
    manager_id,
    staff_uuid,
    manager_name,
    manager_phone,
    manager_email,
    manager_status,
    manager_rdate,
    manager_release_date
) VALUES (
    manager_seq.nextval,
    3,
    '김두교',
    '01054931423',
    'friziae2000@gmail.com',
    'ACTIVE',
    SYSDATE,
    NULL
);

INSERT INTO staff (
    staff_uuid,
    staff_id,
    staff_pwd,
    staff_rdate,
    staff_level
) VALUES (
    staff_seq.nextval,
    'admin',
    '1234',
    SYSDATE,
    'SUPER'
);

commit;
 
 

 
 