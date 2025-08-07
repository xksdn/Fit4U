package dev.mvc.food.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DetailDTO {
  /** 요일 - 1~7 월~일 */
  @JsonProperty("fday")
  private int fday;

  /** 식사 종류 - 아침, 점심, 저녁, 간식 */
  @JsonProperty("food_type")
  private String food_type;

  /** 음식 리스트 - 닭가슴살, 고구마 등 */
  @JsonProperty("food_list")
  private String food_list;

  /** 해당 끼니 칼로리 */
  @JsonProperty("meal_calorie")
  private int meal_calorie;

  /** 해당 끼니 탄수화물 */
  @JsonProperty("meal_carb")
  private int meal_carb;

  /** 해당 끼니 단백질 */
  @JsonProperty("meal_protein")
  private int meal_protein;

  /** 해당 끼니 지방 */
  @JsonProperty("meal_fat")
  private int meal_fat;

}
