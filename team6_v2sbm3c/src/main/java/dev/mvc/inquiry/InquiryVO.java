package dev.mvc.inquiry;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class InquiryVO {

  /** 문의 고유 id */
  private int inquiry_id;

  /** 문의 작성 유저 id */
  private int member_uuid;

  /** 문의 제목 */
  private String title;

  /** 문의 내용 */
  private String content;

  /** 문의 상태 ('대기', '완료' 등) */
  private String status;

  /** 문의 분류 (예: 결제, 회원정보, 기타) */
  private String category;

  /** 문의 등록 시각 */
  private Timestamp created_at;

  /** 삭제 여부 ('N':정상, 'Y':삭제) */
  private String is_deleted;

  /** 문의를 올린 회원의 닉네임 */
  private String nickname;
}
