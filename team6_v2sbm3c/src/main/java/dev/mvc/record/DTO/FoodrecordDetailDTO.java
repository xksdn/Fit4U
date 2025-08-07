package dev.mvc.record.DTO;


import com.fasterxml.jackson.annotation.JsonProperty;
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
public class FoodrecordDetailDTO {

  /** 식사 기록 항목 id */
  @JsonProperty("fitem_id")
  private int fitem_id;

  /** 식사 기록 id */
  @JsonProperty("frecord_id")
  private int frecord_id;

  /** 음식명 */
  @JsonProperty("food_name")
  private String food_name;

  /** 음식량 (숫자) */
  @JsonProperty("quantity_amount")
  private int quantity_amount;

  /** 음식량 (단위) */
  @JsonProperty("quantity_unit")
  private String quantity_unit;

  /** 음식 칼로리 */
  @JsonProperty("calories")
  private int calories;

  /** 음식 단백질 */
  @JsonProperty("protein")
  private int protein;

  /** 음식 탄수화물 */
  @JsonProperty("carbs")
  private int carbs;

  /** 음식 지방 */
  @JsonProperty("fat")
  private int fat;


}
