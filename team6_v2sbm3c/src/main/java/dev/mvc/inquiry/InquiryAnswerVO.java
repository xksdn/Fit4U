package dev.mvc.inquiry;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class InquiryAnswerVO {

  /** 답변 고유 번호 */
  private int answer_id;

  /** 문의 번호 */
  private int inquiry_id;

  /** 답변 관리자 계정 */
  private int staff_uuid;

  /** 답변 내용 */
  private String answer;

  /** 답변 등록 시각 */
  private Timestamp answered_at;

  /** 삭제 여부 (N:정상, Y:삭제) */
  private String is_deleted;

}
