package dev.mvc.food.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class FoodDTO {

  /** 식단 이름 - 고단백 식단, 키토 루틴 등 */
  @JsonProperty("food_name")
  private String food_name;

  /** 식단 목표 - 감량, 벌크업, 건강식 등 */
  @JsonProperty("food_goal")
  private String food_goal;

  /** 1일 목표 칼로리 */
  @JsonProperty("daily_calorie_goal")
  private int daily_calorie_goal;

  /** 각 끼니별 상세 내역 */
  @JsonProperty("food_details")
  private List<DetailDTO> food_details;
  
  /** 식단 생성 유저  */
  @JsonProperty("author")
  private String author;

  /** 식단 번호 */
  @JsonProperty("id")
  private int id;
  
  /** 식단 생성일 */
  @JsonProperty("food_date")
  private String food_date;
}
