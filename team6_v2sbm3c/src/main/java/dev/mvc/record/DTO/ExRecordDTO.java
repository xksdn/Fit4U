package dev.mvc.record.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ExRecordDTO {

  /** 운동기록 헤더 ID */
  @JsonProperty("exrecord_id")
  private int exrecord_id;

  /** 유저 ID */
  @JsonProperty("member_uuid")
  private int member_uuid;

  /** 기록 날짜 */
  @JsonProperty("exrecord_date")
  private String exrecord_date;

  @JsonProperty("items")
  private List<ExRecordDetailDTO> items;

}
