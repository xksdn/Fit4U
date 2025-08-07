package dev.mvc.inquiry;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class InquiryProc implements InquiryProcInter{

  @Autowired
  private InquiryDAOInter inquiryDAO;


  @Override
  public int create(InquiryVO inquiryVO) {
    return this.inquiryDAO.create(inquiryVO);
  }

  @Override
  public ArrayList<InquiryVO> list(int member_uuid) {
    return this.inquiryDAO.list(member_uuid);
  }

  @Override
  public ArrayList<InquiryVO> listAll() {
    return this.inquiryDAO.listAll();
  }

  @Override
  public InquiryVO read(int inquiry_id) {
    return this.inquiryDAO.read(inquiry_id);
  }

  @Override
  public int update(InquiryVO inquiryVO) {
    return this.inquiryDAO.update(inquiryVO);
  }

  @Override
  public int update_status(InquiryVO inquiryVO) {
    return this.inquiryDAO.update_status(inquiryVO);
  }

  @Override
  public int delete(int inquiry_id) {
    return this.inquiryDAO.delete(inquiry_id);
  }
}
