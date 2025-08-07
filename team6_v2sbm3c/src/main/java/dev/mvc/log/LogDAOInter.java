package dev.mvc.log;

import java.util.ArrayList;
import java.util.HashMap;

import dev.mvc.staff_log.Staff_logVO;

public interface LogDAOInter {
  
  public int LoggedIn(LoginLogVO loginlogVO);
  
  public int LoggedOut(int login_log_id);
  
  public int find_memeber_connect_id_from_member_uuid_and_ip_id(HashMap<String, Object> map);
  
  public int staffLoggedIn(Staff_logVO staff_logVO);
  
  //관리자 대시보드 시작 //
  
  /*
   * 회원 로그인 로그 전체 갯수 리턴
   */
  public int countALLMemberLoginlog();
  
  /*
   * 회원 로그인 당일 로그 전체 갯수 리턴
   */
  public int countALLTodayMemberLoginlog();
  
  //관리자 대시보드 종료 //
  
  
}
