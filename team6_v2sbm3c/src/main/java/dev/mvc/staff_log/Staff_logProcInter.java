package dev.mvc.staff_log;

import java.util.ArrayList;

public interface Staff_logProcInter {
  
  /**
   * 관리자 로그 생성
   * @param staff_logVO
   * @return
   */
  public int create(Staff_logVO staff_logVO);
  
  /**
   * 관리자 로그 목록
   * @return
   */
  public ArrayList<Staff_logVO> list();
  
  /**
   * 관리자 로그 조회
   * @param staff_login_ip
   * @return
   */
  public Staff_logVO read(String staff_login_ip);
  
  /**
   * 관리자 로그 삭제
   * @param staff_login_ip
   * @return
   */
  public int delete(String staff_login_ip);
}
