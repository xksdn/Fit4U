DROP TABLE food_record CASCADE CONSTRAINTS; -- ?ûê?ãù Î¨¥Ïãú?ïòÍ≥? ?Ç≠?†ú Í∞??ä•
DROP TABLE food_record;

commit;


CREATE TABLE food_record (
    frecord_id      NUMBER(7)       NOT NULL PRIMARY KEY,
    member_uuid     NUMBER(7)       NOT NULL,
    frecord_date    DATE            NOT NULL,
    meal_type       VARCHAR(10)    NOT NULL,
    file1           VARCHAR(100)          NULL,  -- ?õêÎ≥? ?åå?ùºÎ™? image
    file1saved      VARCHAR(100)          NULL,  -- ???û•?êú ?åå?ùºÎ™?, image
    thumb1          VARCHAR(100)          NULL,   -- preview image
    size1           NUMBER(10)      DEFAULT 0 NULL,  -- ?åå?ùº ?Ç¨?ù¥Ï¶?
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
);


DROP SEQUENCE food_record_seq;

CREATE SEQUENCE food_record_seq
  START WITH 1                -- ?ãú?ûë Î≤àÌò∏
  INCREMENT BY 1            -- Ï¶ùÍ?Í∞?
  MAXVALUE 9999999999  -- ÏµúÎ?Í∞?: 9999999999 --> NUMBER(10) ???ùë
  CACHE 2                        -- 2Î≤àÏ? Î©îÎ™®Î¶¨Ïóê?ÑúÎß? Í≥ÑÏÇ∞
  NOCYCLE;                      -- ?ã§?ãú 1Î∂??Ñ∞ ?Éù?Ñ±?êò?äî Í≤ÉÏùÑ Î∞©Ï?


COMMENT ON TABLE food_record IS '?ãù?Ç¨ Í∏∞Î°ù ?ó§?çî (?ïú ?Åº ?ã®?úÑ)';
COMMENT ON COLUMN food_record.frecord_id IS 'Í∏∞Î°ùID';
COMMENT ON COLUMN food_record.member_uuid IS '?Ç¨?ö©?ûêID';
COMMENT ON COLUMN food_record.frecord_date IS 'Í∏∞Î°ù?Ç†Ïß?';
COMMENT ON COLUMN food_record.meal_type IS '?Åº?ãàÍµ¨Î∂Ñ';
COMMENT ON COLUMN food_record.file1 IS '?õêÎ≥? ?åå?ùºÎ™? image';
COMMENT ON COLUMN food_record.file1saved IS '???û•?êú ?åå?ùºÎ™?, image';
COMMENT ON COLUMN food_record.thumb1 IS 'preview image';
COMMENT ON COLUMN food_record.size1 IS '?åå?ùº ?Ç¨?ù¥Ï¶?';




---------------------------------------------------------------------------


DROP TABLE food_record_detail CASCADE CONSTRAINTS; -- ?ûê?ãù Î¨¥Ïãú?ïòÍ≥? ?Ç≠?†ú Í∞??ä•
DROP TABLE food_record_detail;



CREATE TABLE food_record_detail (
    fitem_id        NUMBER(7)       NOT NULL PRIMARY KEY,
    frecord_id      NUMBER(7)       NOT NULL,
    food_name       VARCHAR2(100)   NOT NULL,
    quantity_amount NUMBER(10)   NOT NULL,
    quantity_unit   VARCHAR2(10)   NOT NULL,
    calories        NUMBER(10)      NULL,
    protein         NUMBER(10)      NULL,
    carbs           NUMBER(10)      NULL,
    fat             NUMBER(10)      NULL,
    FOREIGN KEY (frecord_id) REFERENCES food_record (frecord_id)
);


DROP SEQUENCE food_record_detail_seq;

CREATE SEQUENCE food_record_detail_seq
  START WITH 1                -- ?ãú?ûë Î≤àÌò∏
  INCREMENT BY 1            -- Ï¶ùÍ?Í∞?
  MAXVALUE 9999999999  -- ÏµúÎ?Í∞?: 9999999999 --> NUMBER(10) ???ùë
  CACHE 2                        -- 2Î≤àÏ? Î©îÎ™®Î¶¨Ïóê?ÑúÎß? Í≥ÑÏÇ∞
  NOCYCLE;                      -- ?ã§?ãú 1Î∂??Ñ∞ ?Éù?Ñ±?êò?äî Í≤ÉÏùÑ Î∞©Ï?



COMMENT ON TABLE food_record_detail IS '?ãù?Ç¨ Í∏∞Î°ù ?ï≠Î™?(?îî?Öå?ùº)';
COMMENT ON COLUMN food_record_detail.fitem_id IS '?ï≠Î™©ID';
COMMENT ON COLUMN food_record_detail.frecord_id IS 'Í∏∞Î°ùID(FK)';
COMMENT ON COLUMN food_record_detail.food_name IS '?ùå?ãùÎ™?';
COMMENT ON COLUMN food_record_detail.quantity_amount IS '?ùå?ãù?üâ';
COMMENT ON COLUMN food_record_detail.quantity_unit IS '?ã®?úÑ';
COMMENT ON COLUMN food_record_detail.calories IS 'ÏπºÎ°úÎ¶?';
COMMENT ON COLUMN food_record_detail.protein IS '?ã®Î∞±Ïßà(g)';
COMMENT ON COLUMN food_record_detail.carbs IS '?ÉÑ?àò?ôîÎ¨?(g)';
COMMENT ON COLUMN food_record_detail.fat IS 'Ïß?Î∞?(g)';






SELECT
  o.owner,
  o.object_name,
  l.session_id    AS sid,
  s.username      AS oracle_user,
  s.program
FROM
  v$locked_object l
  JOIN all_objects o   ON l.object_id = o.object_id
  JOIN v$session s     ON l.session_id = s.sid;



------------------------------------------------------------------------------------------------------------------------------------




DROP TABLE ex_record CASCADE CONSTRAINTS; -- ?ûê?ãù Î¨¥Ïãú?ïòÍ≥? ?Ç≠?†ú Í∞??ä•
DROP TABLE ex_record;

commit;


CREATE TABLE ex_record (
    exrecord_id      NUMBER(7)       NOT NULL PRIMARY KEY,
    member_uuid     NUMBER(7)       NOT NULL,
    exrecord_date    DATE            NOT NULL,
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
);


DROP SEQUENCE ex_record_seq;

CREATE SEQUENCE ex_record_seq
  START WITH 1                -- ?ãú?ûë Î≤àÌò∏
  INCREMENT BY 1            -- Ï¶ùÍ?Í∞?
  MAXVALUE 9999999999  -- ÏµúÎ?Í∞?: 9999999999 --> NUMBER(10) ???ùë
  CACHE 2                        -- 2Î≤àÏ? Î©îÎ™®Î¶¨Ïóê?ÑúÎß? Í≥ÑÏÇ∞
  NOCYCLE;                      -- ?ã§?ãú 1Î∂??Ñ∞ ?Éù?Ñ±?êò?äî Í≤ÉÏùÑ Î∞©Ï?


COMMENT ON TABLE ex_record IS '?ö¥?èô Í∏∞Î°ù ?ó§?çî';
COMMENT ON COLUMN ex_record.exrecord_id IS 'Í∏∞Î°ùID';
COMMENT ON COLUMN ex_record.member_uuid IS '?Ç¨?ö©?ûêID';
COMMENT ON COLUMN ex_record.exrecord_date IS 'Í∏∞Î°ù?Ç†Ïß?';






DROP TABLE ex_record_detail CASCADE CONSTRAINTS; -- ?ûê?ãù Î¨¥Ïãú?ïòÍ≥? ?Ç≠?†ú Í∞??ä•
DROP TABLE ex_record_detail;



CREATE TABLE ex_record_detail (
    exitem_id        NUMBER(7)       NOT NULL PRIMARY KEY,
    exrecord_id      NUMBER(7)       NOT NULL,
    ex_name         VARCHAR2(100)   NOT NULL,
    set_cnt         NUMBER(10)   NOT NULL,
    cnt             NUMBER(10)   NOT NULL,
    ex_unit         VARCHAR2(10)  NOT NULL,
    FOREIGN KEY (exrecord_id) REFERENCES ex_record (exrecord_id)
);




DROP SEQUENCE ex_record_detail_seq;

CREATE SEQUENCE ex_record_detail_seq
  START WITH 1                -- ?ãú?ûë Î≤àÌò∏
  INCREMENT BY 1            -- Ï¶ùÍ?Í∞?
  MAXVALUE 9999999999  -- ÏµúÎ?Í∞?: 9999999999 --> NUMBER(10) ???ùë
  CACHE 2                        -- 2Î≤àÏ? Î©îÎ™®Î¶¨Ïóê?ÑúÎß? Í≥ÑÏÇ∞
  NOCYCLE;                      -- ?ã§?ãú 1Î∂??Ñ∞ ?Éù?Ñ±?êò?äî Í≤ÉÏùÑ Î∞©Ï?



COMMENT ON TABLE ex_record_detail IS '?ö¥?èô Í∏∞Î°ù ?ï≠Î™?(?îî?Öå?ùº)';
COMMENT ON COLUMN ex_record_detail.exitem_id IS '?ï≠Î™©ID';
COMMENT ON COLUMN ex_record_detail.exrecord_id IS 'Í∏∞Î°ùID(FK)';
COMMENT ON COLUMN ex_record_detail.ex_name IS '?ö¥?èôÎ™?';
COMMENT ON COLUMN ex_record_detail.set_cnt IS '?ïú ?ö¥?èô?ãπ ?Ñ∏?ä∏ ?àò';
COMMENT ON COLUMN ex_record_detail.cnt IS '?Ñ∏?ä∏?ãπ ?ã§?ñâ ?àò';
COMMENT ON COLUMN ex_record_detail.ex_unit IS '?ã®?úÑ (?öü?àò, Î∂?, Ï¥?..)';














SELECT FRECORD_ID, MEMBER_UUID, FRECORD_DATE, MEAL_TYPE FROM FOOD_RECORD
WHERE MEMBER_UUID = 21
ORDER BY FRECORD_DATE;


SELECT DISTINCT MEAL_TYPE FROM FOOD_RECORD WHERE MEMBER_UUID = 21;


SELECT * FROM food_record
WHERE member_uuid = 21
  AND frecord_date = '25/07/02'
  AND meal_type = 'breakfast';
  
  

SELECT frecord_id, member_uuid, frecord_date, meal_type FROM food_record
WHERE member_uuid = 21
ORDER BY frecord_date;

SELECT * FROM food_record
WHERE member_uuid = 21
  AND frecord_date = '25/07/02'
  AND meal_type = 'breakfast';

SELECT frecord_id, member_uuid, frecord_date, meal_type 
FROM food_record
WHERE frecord_date LIKE '%07%';

SELECT * FROM food_record
WHERE member_uuid = 21
  AND TO_CHAR(frecord_date, 'YY/MM/DD') = '25/07/02'
  AND meal_type = 'breakfast';
