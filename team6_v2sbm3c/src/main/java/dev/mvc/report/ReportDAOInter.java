package dev.mvc.report;

import java.util.ArrayList;
import java.util.Map;

public interface ReportDAOInter {

  /**
   * 종합 리포트 생성
   * */
  public int create (ReportVO reportVO);


  /**
   * 유저별 종합 리포트 전체 리스트
   * */
  public ArrayList<ReportVO> list_all(int member_uuid);


  /**
   * 종합 리포트 세부 내역 조회
   * */
  public ReportVO read(int report_id);

  /**
   * 검색 + 페이징
   * */
  public ArrayList<ReportVO> searchPaging(Map<String, Object> params);


  /**
   * 페이징 카운트
   * */
  public int count(Map<String, Object> params);

  /**
   * 리포트명 수정
   * */
  public int update(ReportVO reportVO);


  /**
   * 종합 리포트 삭제
   * */
  public int delete(int report_id);

  public ReportVO report_summary(int member_uuid);
  
  /*
   * 데이터가 존재하는 지 검사(null 방지)
   */
  public int isReportExist(int member_uuid);
  
}
