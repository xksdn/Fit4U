package dev.mvc.record.DTO;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**

CREATE TABLE food_record (
        frecord_id      NUMBER(7)       NOT NULL PRIMARY KEY,
        member_uuid     NUMBER(7)       NOT NULL,
        frecord_date    DATE            NOT NULL,
        meal_type       VARCHAR(10)    NOT NULL,
        FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
 );
 */


@Data
public class FoodrecordDTO {


  /** 식사 기록 id */
  @JsonProperty("frecord_id")
  private int frecord_id;

  /** 사용자 id */
  @JsonProperty("member_uuid")
  private int member_uuid;

  /** 기록 날짜 */
  @JsonProperty("frecord_date")
  private String frecord_date;

  /** 끼니 (아침, 점심, 저녁, 간식) */
  @JsonProperty("meal_type")
  private String meal_type;

  @JsonProperty("items")
  private List<FoodrecordDetailDTO> items;

}
