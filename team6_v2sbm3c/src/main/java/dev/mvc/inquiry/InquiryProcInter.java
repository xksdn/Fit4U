package dev.mvc.inquiry;

import java.util.ArrayList;

public interface InquiryProcInter {


  /**
   * 문의 생성
   * */
  public int create(InquiryVO inquiryVO);


  /**
   * 유저별 문의사항 리스트
   * */
  public ArrayList<InquiryVO> list(int member_uuid);


  /**
   * 모든 문의사항 리스트 (관리자)
   * */
  public ArrayList<InquiryVO> listAll();


  /**
   * 특정 문의사항
   * */
  public InquiryVO read(int inquiry_id);


  /**
   * 문의사항 수정
   * */
  public int update(InquiryVO inquiryVO);


  /**
   * 문의사항 상태 수정
   * */
  public int update_status(InquiryVO inquiryVO);


  /**
   * 문의사항 삭제(is_deleted 수정)
   * */
  public int delete(int inquiry_id);

}
