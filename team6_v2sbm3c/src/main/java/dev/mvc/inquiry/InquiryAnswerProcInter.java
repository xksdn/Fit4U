package dev.mvc.inquiry;

import java.util.ArrayList;

public interface InquiryAnswerProcInter {

  public int upsert(InquiryAnswerVO inquiryAnswerVO);


  /** 답변 생성 */
  public int create(InquiryAnswerVO inquiryAnswerVO);

  /** 답변 조회 */
  public InquiryAnswerVO read(int answer_id);


  public InquiryAnswerVO readByInquiryId(int inquiry_id);

  /** 답변 수정 */
  public int update(InquiryAnswerVO inquiryAnswerVO);


  /** 답변 삭제 */
  public int delete(int inquiry_id);


  /** 관리자별 답변 조회 */
  public ArrayList<InquiryAnswerVO> listByStaffUuid(int staff_uuid);

}
