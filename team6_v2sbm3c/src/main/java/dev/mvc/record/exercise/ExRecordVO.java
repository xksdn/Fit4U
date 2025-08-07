package dev.mvc.record.exercise;


import lombok.Data;

import java.sql.Timestamp;

@Data
public class ExRecordVO {

  /** 운동기록 헤더 ID */
  private int exrecord_id;

  /** 유저 ID */
  private int member_uuid;

  /** 기록 날짜 */
  private Timestamp exrecord_date;


}
