package dev.mvc.record.exercise;

import lombok.Data;

@Data
public class ExRecordDetailVO {

  /** 운동 세부기록 ID */
  private int exitem_id;

  /** 운동 기록 ID */
  private int exrecord_id;

  /** 운동 이름 */
  private String ex_name;

  /** 운동별 총 세트 수 */
  private int set_cnt;

  /** 운동 세트별 실행 수 */
  private int cnt;

  /** 실행 횟수 단위 */
  private String ex_unit;

}
