package dev.mvc.ip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface IpProcInter {
  

  public Map<String, Object> getIpInfo(String connection_ip);
  
  public String when_ip_joinned(String ip, String member_id);
  
  public int check_ip_exists(String ip_address);
  
//  public int check_member_connect_exists(HashMap<String, Object> map);
  
  public int create_member_connect(String member_id, String ip, String cerification, String connect_status);
  
  public List<Map<String, Object>> ip_search_paging(Map map, int  now_page, int record_per_page);
  
//  public ArrayList<?> search_paging(Map map, int  now_page, int record_per_page, int type);
  
  public List<Map<String, Object>> search_paging(Map<String, Object> map, int now_page, int record_per_page, int type); 
  
  public String pagingBox(int now_page, Map map, int search_count, int record_per_page,
      int page_per_block);
  
  public int count_list_RECORD(Map map, int type);
  
  
  //아이디와 타입으로 VO를 업데이트 또는 조회 하는 함수
  /*
   * @params : map(조회 된 VO의 컬럼)
   * @return : 조회 된 VO
   */
  public Object update_VO_dynamic(Map<String, Object> params);
  /*
   * @params : map(int id, String VO_NAME) VO_NAME 조회 할 레코드에 매핑 되어 있는 VO클래스를
   * 이름으로 나타냄(예 : IPVO, MEMBERVO... 등) id 조회 된 레코드의 pk, 
   * @return : 조회 된 VO
   */
  public Object getVOFromIdAndType(Map<String, Object>params);
  
  public int ip_address_to_ip_id(String ip_address);
  
  public String when_ip_first_joinned(String ip);
  
  public int createJoinIPRecord(IpVO ipVO);
  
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
