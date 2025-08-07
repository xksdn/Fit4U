package dev.mvc.ip;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface IpDAOInter {
  
  public int create(IpVO ipVO);
  
  public int check_ip_exists(String  ip);
  
  public String ip_is_block(int ip_id);
  
  public int ip_connect_log_create(IpConnectVO ipconnectVO);
  
  public int count_ip_connect_in_limit_time(HashMap<String, Object> map);
  
  public int ip_address_to_ip_id(String ip);
  
  public int update_ip_enable_to_blocked(int ip_id);
  public int update_ip_blocked_to_enable(int ip_id);
  
  public int create_member_connect(MemberConnectVO memberconnectVO);
  
  public int check_member_connect_exists(HashMap<String, Object> map);
  
  public int member_id_to_member_uuid(String member_id);
  
  public List<Map<String, Object>> ip_search_paging(Map<String, Object> map);
  public List<Map<String, Object>> ip_connect_search_paging(Map<String, Object> map);
  public List<Map<String, Object>> member_connect_search_paging(Map<String, Object> map);
  public List<Map<String, Object>> login_log_search_paging(Map<String, Object> map);

  
  public int count_JOIN_IP_RECORD(Map map);
  public int count_ip_connect_record(Map map);
  public int count_member_connect_record(Map map);
  public int count_login_log_record(Map map);
  
  public int join_ip_record_update(IpVO ipVO);
  public int ip_connect_record_update(IpConnectVO ipConnectVO); 
  public int member_connect_record_update(MemberConnectVO memberConnectVO);
  
  public IpVO read_record_from_JOIN_IP(int ip_id);
  public MemberConnectVO read_record_from_MEMBER_CONNECT(int member_connect_id);
  
  //괸리자 대시 보스 블록 시작-----//
  /*
   * JOIN 아이피 레코드 갯수를 리턴
   */
  public int countAllJoinIPRecord();
  
  /*
   * JOIN_IP 블락당한(ip_is_block ='Y') 아이피 레코드 갯수를 리턴
   */
  public int countALLBlockedIPRecord();
  
  /*
   * 아이피 접속 로그 전체 갯수 리턴
   */
  public int countALLIpConnectLog();
  
  /*
   * 아이피 접속 로그 접속 성공(ip_connect_connected = 'Y') 갯수 리턴
   */
  public int countALLSuccessIpConnectLog();
  
  /*
   * 아이피 접속 로그 접속 성공(ip_connect_connected = 'N') 갯수 리턴
   */
  public int countALLFailedIpConnectLog();
  
  /*
   * 회원 인증 전체 갯수 리턴
   */
  public int countALLMemberConnect();
  
  /*
   * 회원 인증 비정상 상태(member_connect_status = 'N') 갯수 리턴
   */
  public int countALLStatusIsNFromMemberConnect();
  //괸리자 대시 보스 블록 종료-----//
  
  
  
  
  
  

}
