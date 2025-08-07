package dev.mvc.exercise.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ExerciseDetailDTO {

    private int exercise_id;
    
    /** 운동 이름 */
    @JsonProperty("exercise_name")
    private String exercise_name;

    /** 세트 수 */
    @JsonProperty("set_cnt")
    private int set_cnt;

    /** 반복 횟수 또는 시간 */
    @JsonProperty("cnt")
    private int cnt;

    /** 단위 (개, 분, 초 등) */
    @JsonProperty("unit")
    private String unit;
    
    @JsonProperty("kcal")
    private int kcal;
    
    @JsonProperty("ex_days")
    private int ex_days;

    // 필요하다면 YouTube 링크 등도 추가 가능
    // @JsonProperty("ex_youtube")
    // private String exYoutube;
}
