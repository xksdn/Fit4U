DROP TABLE JOIN_IP;

CREATE TABLE JOIN_IP (
	ip_id NUMBER(10) NOT NULL PRIMARY KEY,
	ip_address VARCHAR2(200) NOT NULL,
	ip_country_name VARCHAR2(200),
	ip_country_code VARCHAR2(10),
	ip_region_name VARCHAR2(200),
	ip_region_code VARCHAR2(10),
	ip_city_name VARCHAR2(200),
	ip_isp VARCHAR2(100),
	ip_rdate DATE DEFAULT SYSDATE NOT NULL,
	ip_mdate DATE DEFAULT SYSDATE NOT NULL,
	ip_is_block VARCHAR2(1) DEFAULT 'N' NOT NULL,
	ip_is_mobile VARCHAR2(1) DEFAULT 'N' NOT NULL
);

DROP SEQUENCE join_ip_seq;

CREATE SEQUENCE join_ip_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지


DROP TABLE ip_connect_log;

CREATE TABLE ip_connect_log (
	ip_connect_id    NUMBER(10)              NOT NULL PRIMARY KEY,
	ip_id            NUMBER(10)              NOT NULL,
	ip_connect_rdate DATE DEFAULT SYSDATE    NOT NULL,
	ip_is_connected  VARCHAR(1) DEFAULT 'N'  NOT NULL,
	ip_connect_fail  VARCHAR(100) NULL,
    
    FOREIGN KEY (ip_id) REFERENCES JOIN_IP (ip_id)
);

DROP SEQUENCE ip_connect_log_seq;

CREATE SEQUENCE ip_connect_log_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지


DROP TABLE member_connect;

CREATE TABLE member_connect (
    member_connect_id       NUMBER(7)       NOT NULL PRIMARY KEY,
    member_uuid           NUMBER(10)       NOT NULL,
    ip_id                 NUMBER(10)     NOT NULL,
    connection_date       DATE            DEFAULT SYSDATE NOT NULL,
    certification         VARCHAR(20)     DEFAULT 'email' NOT NULL,
    member_connect_status   VARCHAR(20)     DEFAULT 'active' NULL,
    
    FOREIGN KEY (member_uuid) REFERENCES MEMBER (member_uuid),
    FOREIGN KEY (ip_id)     REFERENCES JOIN_IP (ip_id)
);

DROP SEQUENCE member_connect_seq;

CREATE SEQUENCE member_connect_seq
START WITH 1         -- 시작 번호
INCREMENT BY 1       -- 증가값
MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
CACHE 2              -- 2번은 메모리에서만 계산
NOCYCLE;             -- 다시 1부터 생성되는 것을 방지


DROP TABLE IF EXISTS MEMBER_LOGIN_LOG;

CREATE TABLE MEMBER_LOGIN_LOG (
	LOGIN_LOG_ID	NUMBER(10)	NOT NULL PRIMARY KEY,
	member_connect_id	NUMBER(7)	NOT NULL,
	member_LOGIN_DATE	DATE	DEFAULT SYSDATE NOT NULL,
	member_LOGOUT_DATE	DATE	NULL,
    FOREIGN KEY (member_connect_id) REFERENCES member_connect (member_connect_id)
);

SELECT ip_connect_id, ip_c.ip_id, ip.ip_address, ip_connect_rdate, ip_is_connected, ip_connect_fail
      FROM IP_CONNECT_LOG ip_c
      INNER JOIN JOIN_IP ip ON ip_c.ip_id = ip.ip_id
      where ip_address = '121.78.128.113'


SELECT count(*)
from ip_connect_log

