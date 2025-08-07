DROP TABLE contents;
DROP TABLE contentsgood;
DROP TABLE reply;

DROP TABLE contents CASCADE CONSTRAINTS;

CREATE TABLE CONTENTS(
        contentsno                            NUMBER(10)         NOT NULL,
        member_uuid                           NUMBER(10)     NOT NULL , -- FK
        member_id                             VARCHAR2(200)         NULL,
        title                                 VARCHAR2(200)         NOT NULL,
        content                               CLOB                  NOT NULL,
        recom                                 NUMBER(7)         DEFAULT 0         NOT NULL,
        cnt                                   NUMBER(7)         DEFAULT 0         NOT NULL,
        replycnt                              NUMBER(7)         DEFAULT 0         NOT NULL,
        passwd                                VARCHAR2(100)         NOT NULL,
        word                                  VARCHAR2(200)         NULL ,
        rdate                                 DATE                  NOT NULL,
        file1                                 VARCHAR(100)          NULL,  -- 원본 파일명 image
        file1saved                            VARCHAR(100)          NULL,  -- 저장된 파일명, image
        thumb1                                VARCHAR(100)          NULL,   -- preview image
        size1                                 NUMBER(10)      DEFAULT 0 NULL,  -- 파일 사이즈
        map                                   VARCHAR2(1000)            NULL,
        youtube                               VARCHAR2(1000)            NULL,
        mp4                                   VARCHAR2(100)             NULL,
        emotion                               NUMBER(1)       DEFAULT 1     NOT NULL,
        summary                               VARCHAR(1000)                 NULL,
        PRIMARY KEY (contentsno),
        FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
);

COMMENT ON TABLE contents is '컨텐츠';
COMMENT ON COLUMN contents.contentsno is '컨텐츠 번호';
COMMENT ON COLUMN contents.member_uuid is '유저 번호';
COMMENT ON COLUMN contents.member_id is '유저 ID';
COMMENT ON COLUMN contents.title is '제목';
COMMENT ON COLUMN contents.content is '내용';
COMMENT ON COLUMN contents.recom is '추천수';
COMMENT ON COLUMN contents.cnt is '조회수';
COMMENT ON COLUMN contents.replycnt is '댓글수';
COMMENT ON COLUMN contents.passwd is '패스워드';
COMMENT ON COLUMN contents.word is '검색어';
COMMENT ON COLUMN contents.rdate is '등록일';
COMMENT ON COLUMN contents.file1 is '메인 이미지';
COMMENT ON COLUMN contents.file1saved is '실제 저장된 메인 이미지';
COMMENT ON COLUMN contents.thumb1 is '메인 이미지 Preview';
COMMENT ON COLUMN contents.size1 is '메인 이미지 크기';
COMMENT ON COLUMN contents.map is '지도';
COMMENT ON COLUMN contents.youtube is 'Youtube 영상';
COMMENT ON COLUMN contents.mp4 is '영상';
COMMENT ON COLUMN contents.visible is '출력 모드';
COMMENT ON COLUMN contents.emotion is '감정분석';
COMMENT ON COLUMN contents.summary is '요약';

DROP SEQUENCE contents_seq;

CREATE SEQUENCE contents_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지
  
  
  ALTER TABLE contents ADD member_id VARCHAR2(20);
  
SELECT column_name 
FROM user_tab_columns 
WHERE table_name = 'CONTENTS' 
ORDER BY column_id;

SELECT summary FROM contents WHERE ROWNUM = 1;

DESCRIBE CONTENTS;

INSERT INTO contents(
  contentsno, member_uuid, title, content, passwd, rdate,
  file1, file1saved, thumb1, size1, map, youtube, mp4,
  emotion, summary, word, recom, cnt, replycnt, member_id
) VALUES (
  contents_seq.NEXTVAL, 1, '테스트 제목', '테스트 내용', '1234', SYSDATE, NULL, NULL, NULL, 0, NULL, NULL, NULL, 1, '요약 테스트', NULL, 0, 0, 0, 'testuser'
);
commit;
DESCRIBE CONTENTS;

SET LINESIZE 2000;
SELECT DBMS_METADATA.GET_DDL('TABLE', 'CONTENTS', 'KD') FROM DUAL;
SELECT TABLE_NAME FROM USER_TABLES;

SELECT c.contentsno, c.member_uuid, m.member_id, c.title, c.content, c.recom, c.cnt, c.replycnt,
       c.rdate, c.file1, c.file1saved, c.thumb1, c.size1, c.map, c.youtube, r
FROM (
  SELECT c.contentsno, c.member_uuid, m.member_id, c.title, c.content, c.recom, c.cnt, c.replycnt,
         c.rdate, c.file1, c.file1saved, c.thumb1, c.size1, c.map, c.youtube,
         rownum as r
  FROM (
    SELECT c.contentsno, c.member_uuid, m.member_id, c.title, c.content, c.recom, c.cnt, c.replycnt,
           c.rdate, c.file1, c.file1saved, c.thumb1, c.size1, c.map, c.youtube
    FROM contents c
    JOIN member m ON c.member_uuid = m.member_uuid
    -- <choose> ... </choose> 동적 SQL 부분 대체
    -- 검색 조건이 없는 경우 (word가 null 또는 빈 문자열일 때)
    -- WHERE 절을 아예 제거하거나 1=1과 같이 항상 참인 조건을 사용합니다.
    -- (예시: WHERE 1=1)

    -- word가 있는 경우 (예: '테스트'라는 단어로 검색)
    -- WHERE (UPPER(c.title) LIKE '%' || UPPER('테스트') || '%'
    --     OR UPPER(c.content) LIKE '%' || UPPER('테스트') || '%'
    --     OR UPPER(c.word) LIKE '%' || UPPER('테스트') || '%')
    
    -- 지금은 검색 조건이 없다고 가정하고 `WHERE` 절을 비워둡니다.
    ORDER BY c.contentsno DESC
  )
)
WHERE r >= 1 AND r <= 10; -- Mybatis의 #{start_num}과 #{end_num} 대신 실제 값 사용

ALTER TABLE contents MODIFY member_id NULL;