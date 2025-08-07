package dev.mvc.exercise.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
CREATE TABLE exercise(
    routine_id    NUMBER(7)         NOT NULL,
    member_uuid   NUMBER(7)         NOT NULL,
    routine_name  VARCHAR2(20)      NOT NULL,
    goal          VARCHAR2(20)      NULL,
    edate         DATE              NOT NULL,
    diff          NUMBER(3)         NOT NULL,
    period        NUMBER(3)         NOT NULL,
    tdee          NUMBER(5)         NOT NULL,
    change_tdee   NUMBER(5)         NOT NULL,
    PRIMARY KEY (routine_id),
    FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
)
 * */

@Data
public class ExerciseDTO {

  /** 루틴 이름 */
  @JsonProperty("routine_name")
  private String routine_name;
  
  /** 작성자명 */
  @JsonProperty("author")
  private String author;

  /** 목표 */
  @JsonProperty("goal")
  private String goal;
  
  /** 생성일 */
  @JsonProperty("edate")
  private String edate;

  /** 난이도 */
  @JsonProperty("diff")
  private String diff;
  
  /** 목표기간 */
  @JsonProperty("period")
  private Number period;
  
  /** 기초대사량 */
  @JsonProperty("tdee")
  private Number tdee;
  
  @JsonProperty("activity_level")
  private String activity_level;
  
  @JsonProperty("can")
  private String can;
  
  /** 변화대사량 */
  @JsonProperty("avg_kcal")
  private Float avg_kcal;

  /** 변화대사량 */
  @JsonProperty("id")
  private int id;
  
  /** 하루 운동 목록 */
  @JsonProperty("exercises")
  private List<ExerciseDetailDTO> exercises;
}
