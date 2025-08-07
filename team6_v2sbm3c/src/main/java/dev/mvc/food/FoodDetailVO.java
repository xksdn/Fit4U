package dev.mvc.food;


import lombok.Data;

/**
 * CREATE TABLE food_detail (
 *     fdetail_id      NUMBER(7)       NOT NULL PRIMARY KEY,
 *     food_id         NUMBER(7)       NOT NULL,
 *     fday            NUMBER(7)       NOT NULL,
 *     food_type       VARCHAR2(10)    NOT NULL,
 *     food_list       VARCHAR2(200)   NOT NULL,
 *     meal_calorie    NUMBER(10)      NOT NULL,
 *     FOREIGN KEY (food_id) REFERENCES food (food_id)
 * )
 * */

@Data
public class FoodDetailVO {
  /** 식단 디테일 번호 */
  private int fdetail_id;

  /** 식단 번호 */
  private int food_id;

  /** 요일 - 1~7 월~일 */
  private int fday;

  /** 식사 종류 - 아침, 점심, 저녁, 간식 */
  private String food_type;

  /** 음식 리스트 - 닭가슴살, 고구마 등 */
  private String food_list;

  /** 해당 끼니 칼로리 */
  private int meal_calorie;

  /** 해당 끼니 탄수화물 */
  private int meal_carb;

  /** 해당 끼니 단백질 */
  private int meal_protein;

  /** 해당 끼니 지방 */
  private int meal_fat;

}
