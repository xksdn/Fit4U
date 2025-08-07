package dev.mvc.calendar;

import lombok.Data;

/**
 * CREATE TABLE calendar (
 *   cal_id        NUMBER(15)    NOT NULL PRIMARY KEY,
 *   member_uuid   NUMBER(7)     NOT NULL,
 *   routine_id   NUMBER(7)     NOT NULL,
 *   food_id       NUMBER(7)     NOT NULL,
 *   cal_date      VARCHAR2(20)  NOT NULL,
 *   cal_title     VARCHAR2(40)  NOT NULL,
 *   ex_note       VARCHAR2(500),
 *   food_note     VARCHAR2(500),
 *   FOREIGN KEY (member_uuid) REFERENCES member (member_uuid),
 *   FOREIGN KEY (routine_id) REFERENCES do_exercise (routine_id),
 *   FOREIGN KEY (food_id) REFERENCES food (food_id)
 * );
 * */

@Data
public class CalendarVO {

  /** 캘린더 id (pk) */
  private int cal_id;

  /** 유저 번호 */
  private int member_uuid;

  /** 운동 루틴 id (fk) */
  private int routine_id;

  /** 식단 id (fk) */
  private int food_id;

  /** 기록 대상 날짜 */
  private String cal_date;

  /** 캘린더 메모 제목 */
  private String cal_title;

  /** 운동 기록 내용 */
  private String ex_note;

  /** 식단 기록 내용 */
  private String food_note;
}
