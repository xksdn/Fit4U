package dev.mvc.exercise;


import lombok.Data;

/**
CREATE TABLE exercise(
    routine_id    NUMBER(7)         NOT NULL,
    member_uuid   NUMBER(7)         NOT NULL,
    routine_name  VARCHAR2(20)      NOT NULL,
    goal          VARCHAR2(20)      NOT NULL,
    goal_weight   NUMBER(7)         NOT NULL,
    edate         DATE              NOT NULL,
    diff          NUMBER(3)         NOT NULL,
    period        NUMBER(3)         NOT NULL,
    activity_level VARCHAR2(20)     NOT NULL,
    can         VARCHAR2(10)        NOT NULL,
    tdee          NUMBER(5)         NOT NULL,
    avg_kcal      NUMBER(5)         NOT NULL,
    PRIMARY KEY (routine_id),
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
)
 * */

@Data
public class ExerciseVO {
  /** 루틴 번호 */
  private int routine_id;

  /** 유저 번호 */
  private int member_uuid;

  /** 루틴 이름 */
  private String routine_name;

  /** 목표 */
  private String goal;
  
  /** 목표 */
  private Float goal_weight;
  
  /** 생성일 */
  private String edate;

  /** 난이도 */
  private String diff;
  
  /** 목표기간 */
  private int period;
  
  private String activity_level;
  
  private String can;
  
  /** 기초대사량 */
  private Float tdee;
  
  /** 변화대사량 */
  private Float avg_kcal;

}
