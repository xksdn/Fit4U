package dev.mvc.record.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ExRecordDetailDTO {

  /** 운동 세부기록 ID */
  @JsonProperty("exitem_id")
  private int exitem_id;

  /** 운동 기록 ID */
  @JsonProperty("exrecord_id")
  private int exrecord_id;

  /** 운동 이름 */
  @JsonProperty("ex_name")
  private String ex_name;

  /** 운동별 총 세트 수 */
  @JsonProperty("set_cnt")
  private int set_cnt;

  /** 운동 세트별 실행 수 */
  @JsonProperty("cnt")
  private int cnt;

  /** 실행 횟수 단위 */
  @JsonProperty("ex_unit")
  private String ex_unit;

}
