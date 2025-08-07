DROP TABLE reply;

DROP TABLE reply CASCADE CONSTRAINTS;

CREATE TABLE REPLY(
    replyno    NUMBER(15)         NOT NULL,
    contentsno   NUMBER(10)         NOT NULL,
    member_uuid      NUMBER(10)         NOT NULL,
    content     VARCHAR2(200)      NOT NULL,
    rdate       DATE               NOT NULL,
    PRIMARY KEY (replyno),
    FOREIGN KEY (contentsno) REFERENCES contents (contentsno),
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
)

COMMENT ON TABLE reply is '댓글';
COMMENT ON COLUMN reply.contentsno is '게시글번호';
COMMENT ON COLUMN reply.replyno is '댓글번호';
COMMENT ON COLUMN reply.member_uuid is '유저ID';
COMMENT ON COLUMN reply.content is '댓글내용';
COMMENT ON COLUMN reply.rdate is '등록일';

DROP SEQUENCE reply_seq;

CREATE SEQUENCE reply_seq
  START WITH 1                -- 시작 번호
  INCREMENT BY 1            -- 증가값
  MAXVALUE 9999999999  -- 최대값: 9999999999 --> NUMBER(10) 대응
  CACHE 2                        -- 2번은 메모리에서만 계산
  NOCYCLE;                      -- 다시 1부터 생성되는 것을 방지
  
commit;

SELECT * FROM member;
SELECT * FROM reply;

    SELECT m.member_id, replyno, contentsno, member_uuid, content, rdate, r
    FROM (
          SELECT m.member_id, replyno, contentsno, member_uuid, content, rdate,rownum as r
          FROM (
                SELECT  m.member_id, p.replyno, p.contentsno, p.member_uuid, p.content, p.rdate
                FROM member m, reply p       
                WHERE (m.member_uuid = p.member_uuid) AND p.contentsno=9
                ORDER BY p.replyno DESC
          )
    )
    WHERE r <= 500;
  
  
    SELECT id, replyno, contentsno, member_uuid, content, rdate, r
    FROM (
          SELECT id, replyno, contentsno, member_uuid, content, rdate,rownum as r
          FROM (
                SELECT  m.member_id, p.replyno, p.contentsno, p.member_uuid, p.content, p.rdate
                FROM member m, reply p       
                WHERE (m.member_uuid = p.member_uuid) AND p.contentsno=9
                ORDER BY p.replyno DESC
          )
    )
    WHERE r <= 500;
    
SELECT id, replyno, contentsno, member_uuid, content, rdate, r
FROM (
      SELECT id, replyno, contentsno, member_uuid, content, rdate,rownum as r
      FROM (
            SELECT  m.member_id as id, p.replyno, p.contentsno, p.member_uuid, p.content, p.rdate
            FROM member m, reply p       
            WHERE (m.member_uuid = p.member_uuid) AND p.contentsno=2
            ORDER BY p.replyno DESC
      )
)
WHERE r <= 500;