package dev.mvc.record.exercise;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ExRecordDetailProc implements ExRecordDetailProcInter{

  @Autowired
  private ExRecordDetailDAOInter exRecordDetailDAO;


  @Override
  public int create(ExRecordDetailVO exRecordDetailVO) {
    int cnt = this.exRecordDetailDAO.create(exRecordDetailVO);

    return cnt;
  }

  @Override
  public ArrayList<ExRecordDetailVO> list(int exrecord_id) {
    ArrayList<ExRecordDetailVO> list = this.exRecordDetailDAO.list(exrecord_id);

    return list;
  }

  @Override
  public ExRecordDetailVO read(int exitem_id) {
    ExRecordDetailVO exRecordDetailVO = this.exRecordDetailDAO.read(exitem_id);

    return exRecordDetailVO;
  }

  @Override
  public int update(ExRecordDetailVO exRecordDetailVO) {
    int cnt = this.exRecordDetailDAO.update(exRecordDetailVO);

    return cnt;
  }

  @Override
  public int delete(int exitem_id) {
    return this.exRecordDetailDAO.delete(exitem_id);
  }

  @Override
  public int deleteByRecord(int exrecord_id) {
    return this.exRecordDetailDAO.deleteByRecord(exrecord_id);
  }
}
