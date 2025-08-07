package dev.mvc.record.food;


import lombok.Data;

/**
CREATE TABLE food_record_detail (
        fitem_id        NUMBER(7)       NOT NULL PRIMARY KEY,
        frecord_id      NUMBER(7)       NOT NULL,
        food_name       VARCHAR2(100)   NOT NULL,
        quantity_amount NUMBER(10)   NOT NULL,
        quantity_unit   VARCHAR2(10)   NOT NULL,
        calories        NUMBER(10)      NOT NULL,
        protein         NUMBER(10)      NOT NULL,
        carbs           NUMBER(10)      NOT NULL,
        fat             NUMBER(10)      NOT NULL,
        FOREIGN KEY (frecord_id) REFERENCES food_record (frecord_id)
 );
*/

@Data
public class FoodrecordDetailVO {

  /** 식사 기록 항목 id */
  private int fitem_id;

  /** 식사 기록 id */
  private int frecord_id;

  /** 음식명 */
  private String food_name;

  /** 음식량 (숫자) */
  private int quantity_amount;

  /** 음식량 (단위) */
  private String quantity_unit;

  /** 음식 칼로리 */
  private int calories;

  /** 음식 단백질 */
  private int protein;

  /** 음식 탄수화물 */
  private int carbs;

  /** 음식 지방 */
  private int fat;


}
