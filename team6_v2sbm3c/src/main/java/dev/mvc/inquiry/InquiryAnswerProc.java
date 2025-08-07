package dev.mvc.inquiry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
@Service
public class InquiryAnswerProc implements InquiryAnswerProcInter{

  public int upsert(InquiryAnswerVO vo) {
    InquiryAnswerVO existing = inquiryAnswerDAO.readByInquiryId(vo.getInquiry_id());
    if (existing != null) {
      vo.setAnswer_id(existing.getAnswer_id());
      return inquiryAnswerDAO.update(vo); // update 쿼리 사용
    } else {
      return inquiryAnswerDAO.create(vo); // insert 쿼리 사용
    }
  }


  @Autowired
  private InquiryAnswerDAOInter inquiryAnswerDAO;

  @Override
  public int create(InquiryAnswerVO inquiryAnswerVO) {
    return this.inquiryAnswerDAO.create(inquiryAnswerVO);
  }

  @Override
  public InquiryAnswerVO read(int answer_id) {
    return this.inquiryAnswerDAO.read(answer_id);
  }

  @Override
  public InquiryAnswerVO readByInquiryId(int inquiry_id) {
    return this.inquiryAnswerDAO.readByInquiryId(inquiry_id);
  }

  @Override
  public int update(InquiryAnswerVO inquiryAnswerVO) {
    return this.inquiryAnswerDAO.update(inquiryAnswerVO);
  }

  @Override
  public int delete(int inquiry_id) {
    return this.inquiryAnswerDAO.delete(inquiry_id);
  }

  @Override
  public ArrayList<InquiryAnswerVO> listByStaffUuid(int staff_uuid) {
    return this.inquiryAnswerDAO.listByStaffUuid(staff_uuid);
  }
}
