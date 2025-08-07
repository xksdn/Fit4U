package dev.mvc.food;


import lombok.Data;

/**
 * CREATE TABLE food (
 *     food_id         NUMBER(7)       NOT NULL PRIMARY KEY,
 *     member_uuid     NUMBER(7)       NOT NULL,
 *     food_name       VARCHAR2(20)    NOT NULL,
 *     food_goal       VARCHAR2(20)    NOT NULL,
 *     daily_calorie_goal    NUMBER(10)      NOT NULL,
 *     food_date       DATE            NOT NULL,
 *     FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
 * )
 * */

@Data
public class FoodVO {
  /** 식단 번호 */
  private int food_id;

  /** 유저 번호 */
  private int member_uuid;

  /** 식단 이름 - 고단백 식단, 키토 루틴 등 */
  private String food_name;

  /** 식단 목표 - 감량, 벌크업, 건강식 등 */
  private String food_goal;

  /** 1일 목표 칼로리 */
  private int daily_calorie_goal;

  /** 식단 생성일 */
  private String food_date;
}
