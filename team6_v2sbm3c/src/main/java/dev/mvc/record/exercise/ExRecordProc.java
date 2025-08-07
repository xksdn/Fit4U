package dev.mvc.record.exercise;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;

@Service
public class ExRecordProc implements ExRecordProcInter{

  @Autowired
  private ExRecordDAOInter exRecordDAO;


  @Override
  public int create(ExRecordVO exRecordVO) {
    int cnt = this.exRecordDAO.create(exRecordVO);

    return cnt;
  }

  @Override
  public ArrayList<ExRecordVO> list(int member_uuid) {
    ArrayList<ExRecordVO> list = this.exRecordDAO.list(member_uuid);

    return list;
  }

  @Override
  public ExRecordVO read(int exrecord_id) {
    ExRecordVO vo = this.exRecordDAO.read(exrecord_id);

    return vo;
  }

  @Override
  public ExRecordVO findByMemberAndDate(Map<String, Object> param) {
    return this.exRecordDAO.findByMemberAndDate(param);
  }

  @Override
  public int update(ExRecordVO exRecordVO) {
    int cnt = this.exRecordDAO.update(exRecordVO);

    return cnt;
  }

  @Override
  public int delete(int exrecord_id) {
    int cnt = this.exRecordDAO.delete(exrecord_id);

    return cnt;
  }
}
