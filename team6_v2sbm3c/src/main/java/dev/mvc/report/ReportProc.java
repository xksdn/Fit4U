package dev.mvc.report;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Map;

@Service
public class ReportProc implements ReportProcInter {

  @Autowired
  private ReportDAOInter reportDAO;


  @Override
  public int create(ReportVO reportVO) {
    return this.reportDAO.create(reportVO);
  }

  @Override
  public ArrayList<ReportVO> list_all(int member_uuid) {
    return this.reportDAO.list_all(member_uuid);
  }

  @Override
  public ReportVO read(int report_id) {
    return this.reportDAO.read(report_id);
  }

  @Override
  public ArrayList<ReportVO> searchPaging(Map<String, Object> params) {
    ArrayList<ReportVO> list = this.reportDAO.searchPaging(params);

    return list;
  }

  @Override
  public int count(Map<String, Object> params) {
    return this.reportDAO.count(params);
  }

  @Override
  public int update(ReportVO reportVO) {
    return this.reportDAO.update(reportVO);
  }

  @Override
  public int delete(int report_id) {
    return this.reportDAO.delete(report_id);
  }
  
  @Override
  public ReportVO report_summary(int member_uuid) {
    
    int count_flag = this.reportDAO.isReportExist(member_uuid);
    if(count_flag == 0) {
      ReportVO reportVO = new ReportVO();
      reportVO.setGoal_score(0);
      reportVO.setCreate_at(Timestamp.valueOf("1900-01-01 00:00:00")); // ✅ 정상 작동
      
      return reportVO;
    }
    
    
      return this.reportDAO.report_summary(member_uuid);
  }
}
