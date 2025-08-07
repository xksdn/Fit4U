package dev.mvc.log;


public interface LogProcInter {
  
  public int LoggedIn(String member_id, String ip_address);
  
  public int LoggedOut(int login_log_id);
  
  public int StaffLoggedIn(String staff_id, String staff_login_ip);
  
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
