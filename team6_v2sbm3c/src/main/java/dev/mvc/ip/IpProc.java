package dev.mvc.ip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import dev.mvc.member.MemberDAOInter;
import dev.mvc.member.MemberVO;
import dev.mvc.member_contact.MemberContactDAOInter;
import dev.mvc.tool.EmailCerification;
import dev.mvc.tool.Tool;

@Component("dev.mvc.ip.IpProc")
public class IpProc implements IpProcInter {

  // 접속 제한 시간 (분 단위)
  private static final int limit_time = 10;

  // 제한 시간 내 접속 허용 횟수
  private static final int limit_count = 100;

  private final RestTemplate restTemplate;
  private final EmailCerification emailCerification;

  public IpProc(RestTemplate restTemplate, EmailCerification emailCerification) {
    this.restTemplate = restTemplate;
    this.emailCerification = emailCerification;
  }

  @Autowired
  private IpDAOInter ipDAO;

  @Autowired
  private MemberDAOInter memberDAO;
  
  @Autowired
  private MemberContactDAOInter memberContactDAO;

  /**
   * IP 차단 여부 확인
   */
  public boolean checkIpBlocked(Map map) {
    Object blocked = map.get("ip_is_block");
    if ((Boolean) blocked == true) {
      return true;
    } else if ((Boolean) blocked == false) {
      return false;
    } else {
      System.out.println("dev-mvc-ip IpProc 오류 발생");
      return true;
    }
  }

  /**
   * 모바일 접속 여부 확인
   */
  public boolean checkIpMobile(Map map) {
    Object mobile = map.get("ip_is_mobile");
    if ((Boolean) mobile == true) {
      return true;
    } else if ((Boolean) mobile == false) {
      return false;
    } else {
      System.out.println("dev-mvc-ip IpProc 오류 발생");
      return true;
    }
  }

  /**
   * 사용자가 접속할 때 IP 관련 처리
   */
  @Override
  public String when_ip_joinned(String ip, String member_id) {
    //테스트계정은 일방적으로 통과통과
    if(member_id.equalsIgnoreCase("user2") || member_id == "user2") {
      return "PASS"; 
    }
    
    int check_ip_is_exists = this.ipDAO.check_ip_exists(ip);
    
    if (check_ip_is_exists == 1) {
      // 접속 이력이 있는 IP
      int ip_id = this.ipDAO.ip_address_to_ip_id(ip);
      return when_ip_not_first_joinned(ip_id, member_id);
    } else if (check_ip_is_exists == 0) {
      // 처음 접속하는 IP
      return when_ip_first_joinned(ip);
    } else {
      return "ERROR";
    }
  }

  /**
   * 이전에 접속한 적 있는 IP 처리
   */
  public String when_ip_not_first_joinned(int ip_id, String member_id) {
    String ip_block = this.ipDAO.ip_is_block(ip_id);

    if (ip_block.toUpperCase() == "Y" || ip_block.toUpperCase().equals("Y")) {
      this.ip_connect_failed(ip_id, "아이피 블락 상태");
      return "BLOCK";
    }

    HashMap<String, Object> map = new HashMap<>();
    map.put("ip_id", ip_id);
    map.put("limit_time", limit_time);

    if (this.ipDAO.count_ip_connect_in_limit_time(map) >= limit_count) {
      this.ipDAO.update_ip_enable_to_blocked(ip_id);
      this.ip_connect_failed(ip_id, "다중 접속 의심");
      return "BLOCK";
    }

    int check_member_flag = this.memberDAO.check_id_duplicate(member_id);

    if (check_member_flag == 0) {
      this.ip_connect_failed(ip_id, "회원 가입 필요");
      return "REGISTER";
    }

    HashMap<String, Object> check_map = new HashMap<>();
    check_map.put("ip_id", ip_id);
    check_map.put("member_uuid", this.ipDAO.member_id_to_member_uuid(member_id));

    int check_member_connect_exists = this.ipDAO.check_member_connect_exists(check_map);

    if (check_member_connect_exists == 1) {
      this.ip_connect_success(ip_id);
      return "PASS";
    }

    if (check_member_connect_exists == 0) {
      this.ip_connect_failed(ip_id, "인증 필요");
      return "EMAIL";
    }

    return "ERROR";
  }

  /**
   * 처음 접속한 IP 처리
   */
  @Override
  public String when_ip_first_joinned(String ip) {
    IpVO ipVO = new IpVO();
    Map<String, Object> map = getIpInfo(ip);
    ipVO.setIp_address((String) map.get("query"));
    ipVO.setIp_country_name((String) map.get("country"));
    ipVO.setIp_country_code((String) map.get("countryCode"));
    ipVO.setIp_region_name((String) map.get("regionName"));
    ipVO.setIp_region_code((String) map.get("region"));
    ipVO.setIp_city_name((String) map.get("city"));
    ipVO.setIp_isp((String) map.get("isp"));

    System.out.println("ipVO : " + ipVO.toString());

    ipDAO.create(ipVO);

    return "EMAIL";
  }

  /**
   * IP 접속 성공 로그 기록
   */
  public void ip_connect_success(int ip_id) {
    IpConnectVO ipconnectVO = new IpConnectVO();
    ipconnectVO.setIp_id(ip_id);
    ipconnectVO.setIp_is_connected("Y");
    this.ipDAO.ip_connect_log_create(ipconnectVO);
  }

  /**
   * IP 접속 실패 로그 기록
   */
  public void ip_connect_failed(int ip_id, String fail_reason) {
    IpConnectVO ipconnectVO = new IpConnectVO();
    ipconnectVO.setIp_id(ip_id);
    ipconnectVO.setIp_connect_fail(fail_reason);
    ipconnectVO.setIp_is_connected("N");
    this.ipDAO.ip_connect_log_create(ipconnectVO);
  }

  /**
   * 외부 API를 통해 IP 정보 가져오기
   */
  @SuppressWarnings("unchecked")
  @Override
  public Map<String, Object> getIpInfo(String connection_ip) {
    String url = "http://ip-api.com/json/" + connection_ip
        + "?fields=status,country,countryCode,region,regionName,city,isp,mobile,query";
    ResponseEntity<Map> responseEntity = restTemplate.getForEntity(url, Map.class);
    System.out.println("responseEntitiy : " + responseEntity);
    return (Map<String, Object>) responseEntity.getBody();
  }

  /**
   * 해당 IP 존재 여부 확인
   */
  @Override
  public int check_ip_exists(String ip_address) {
    int cnt = this.ipDAO.check_ip_exists(ip_address);
    return cnt;
  }

  /**
   * 사용자의 접속 기록 생성
   */
  @Override
  public int create_member_connect(String member_id, String ip_address, String cerification, String connect_status) {
    MemberConnectVO memberConnectVO = new MemberConnectVO();
    memberConnectVO.setMember_uuid(this.ipDAO.member_id_to_member_uuid(member_id));
    memberConnectVO.setIp_id(this.ipDAO.ip_address_to_ip_id(ip_address));
    memberConnectVO.setCertification(cerification);
    memberConnectVO.setMember_connect_status(connect_status);
    int cnt = this.ipDAO.create_member_connect(memberConnectVO);
    return cnt;
  }

  @Override
  public List<Map<String, Object>> search_paging(Map<String, Object> map, int now_page, int record_per_page, int type) {
    int start_num = ((now_page - 1) * record_per_page) + 1;
    int end_num = (start_num + record_per_page) - 1;

    map.put("start_num", start_num);
    map.put("end_num", end_num);

    if (type == Tool.LIST_TYPE_IP) {
      return this.ipDAO.ip_search_paging(map);
    } else if (type == Tool.LIST_TYPE_IP_CONNECT) {
      return this.ipDAO.ip_connect_search_paging(map);
    } else if (type == Tool.LIST_TYPE_MEMBER_CONNECT) {
      return this.ipDAO.member_connect_search_paging(map);
    } else if (type == Tool.LIST_TYPE_LOGIN_LOG) {
      return this.ipDAO.login_log_search_paging(map);
    } else if (type == Tool.LIST_TYPE_MEMBER) {
      return this.memberDAO.member_search_paging(map);
    } else if (type == Tool.LIST_TYPE_STAFF_SEND) {
      return this.memberContactDAO.staff_send_search_paging(map);
    }

    return new ArrayList<>(); // fallback
  }

  @Override
  public List<Map<String, Object>> ip_search_paging(Map map, int now_page, int record_per_page) {

    int start_num = ((now_page - 1) * record_per_page) + 1;
    int end_num = (start_num + record_per_page) - 1;

    map.put("start_num", start_num);
    map.put("end_num", end_num);

    List<Map<String, Object>> list = this.ipDAO.ip_search_paging(map);

    return list;
  }

  @Override
  public String pagingBox(int now_page, Map map, int search_count, int record_per_page, int page_per_block) {

    int total_page = (int) (Math.ceil((double) search_count / record_per_page));

    int total_grp = (int) (Math.ceil((double) total_page / page_per_block));

    int now_grp = (int) (Math.ceil((double) now_page / page_per_block));

    int start_page = ((now_grp - 1) * page_per_block) + 1; // 특정 그룹의 시작 페이지
    int end_page = (now_grp * page_per_block); // 특정 그룹의 마지막 페이지

    StringBuffer str = new StringBuffer(); // String class 보다 문자열 추가등의 편집시 속도가 빠름
    str.append("<div id='paging'>");

    int _now_page = (now_grp - 1) * page_per_block;

    // 이전 그룹 버튼
    if (now_grp >= 2) {
      str.append(
          "<span class='paging_span_box_1'><a href='#' onclick='changeNowPage(" + _now_page + ")'>이전</a></span>");
    }

    // 페이지 번호 버튼
    for (int i = start_page; i <= end_page; i++) {
      if (i > total_page) {
        break;
      }

      if (now_page == i) {
        str.append("<span class='paging_span_box_2'>" + i + "</span>");
      } else {
        str.append(
            "<span class='paging_span_box_1'><a href='#' onclick='changeNowPage(" + i + ")'>" + i + "</a></span>");
      }
    }

    // 다음 그룹 버튼
    if (now_grp < total_grp) {
      int next_page = now_grp * page_per_block + 1;
      str.append(
          "<span class='paging_span_box_1'><a href='#' onclick='changeNowPage(" + next_page + ")'>다음</a></span>");
    }

    str.append("</div>");

    return str.toString();
  }

  @Override
  public int count_list_RECORD(Map map, int type) {
    /**
     * @Author : soldesk
     * @Date : 2025. 6. 17.
     * @Method : count_JOIN_IP_RECORD
     * @return : return 0;
     */

    if (type == Tool.LIST_TYPE_IP) {
      return this.ipDAO.count_JOIN_IP_RECORD(map);
    } else if (type == Tool.LIST_TYPE_IP_CONNECT) {
      return this.ipDAO.count_ip_connect_record(map);
    } else if (type == Tool.LIST_TYPE_MEMBER_CONNECT) {
      return this.ipDAO.count_member_connect_record(map);
    } else if (type == Tool.LIST_TYPE_LOGIN_LOG) {
      return this.ipDAO.count_login_log_record(map);
    } else if (type == Tool.LIST_TYPE_MEMBER) {
      return this.memberDAO.count_member_record(map);
    } else if(type == Tool.LIST_TYPE_STAFF_SEND) {
      return this.memberContactDAO.count_staff_send_record(map);
    }
    
    else {
      return 0;
    }

  }
  
  @Override
  public Object getVOFromIdAndType(Map<String, Object>params) {
    String vo_name = (String) params.get("vo_name");
    int pk_id = (int)params.get("id");
    Object selected_vo = null;
    
    if(vo_name == "CONTACTDETAILSVO" || vo_name.equalsIgnoreCase("CONTACTDETAILSVO")) {
      selected_vo = this.memberContactDAO.selectContactDetailsVOFromContactDetailsID(pk_id);
    }
    
    return selected_vo;
  }

  @Override
  public Object update_VO_dynamic(Map<String, Object> params) {

    String vo_name = (String) params.get("vo_name");
    Object updated_vo = null;

    if (vo_name == "IPVO" || vo_name.equalsIgnoreCase("IPVO")) {
      updated_vo = update_ipVO_from_map(params);

      return updated_vo;
    } else if (vo_name == "MEMBERCONNECTVO" || vo_name.equalsIgnoreCase("MEMBERCONNECTVO")) {
      updated_vo = update_member_connect_from_map(params);

      return updated_vo;
    } else if (vo_name == "MEMBERVO" || vo_name.equalsIgnoreCase("MEMBERVO")) {
      updated_vo = update_member_from_map(params);

      return updated_vo;
    }

    return updated_vo; // updated fail
  }

  public Object update_ipVO_from_map(Map<String, Object> params) {

    int ip_id = this.ipDAO.ip_address_to_ip_id((String) params.get("ip_address"));
    IpVO ipVO = this.ipDAO.read_record_from_JOIN_IP(ip_id);
    ipVO.setIp_address((String) params.get("ip_address"));
    ipVO.setIp_country_name((String) params.get("ip_country_name"));
    ipVO.setIp_region_name((String) params.get("ip_region_name"));
    ipVO.setIp_city_name((String) params.get("ip_city_name"));
    ipVO.setIp_isp((String) params.get("ip_isp"));
    ipVO.setIp_rdate((String) params.get("ip_rdate"));
    ipVO.setIp_mdate((String) params.get("ip_mdate"));
    ipVO.setIp_is_block((String) params.get("ip_is_block"));
    ipVO.setIp_is_mobile((String) params.get("ip_is_mobile"));

    this.ipDAO.join_ip_record_update(ipVO);

    return ipVO;
  }

  public Object update_member_connect_from_map(Map<String, Object> params) {

    int member_connect_id = (int) params.get("member_connect_id");
    MemberConnectVO memberConnectVO = this.ipDAO.read_record_from_MEMBER_CONNECT(member_connect_id);

    memberConnectVO.setMember_connect_status((String) params.get("member_connect_status"));

    memberConnectVO.setMember_id((String) params.get("member_id"));
    memberConnectVO.setIp_address((String) params.get("ip_address"));

    this.ipDAO.member_connect_record_update(memberConnectVO);

    return memberConnectVO;
  }
  
  public Object update_member_from_map(Map<String, Object> params) {

    int member_uuid = (int) params.get("member_uuid");
    MemberVO memberVO = this.memberDAO.read(member_uuid);

    memberVO.setNickname((String) params.get("nickname"));
    memberVO.setEmail((String) params.get("email"));
    memberVO.setPhone_num((String) params.get("phone_num"));
    
    this.memberDAO.updateMemberRecordFromVO(memberVO);

    return memberVO;
  }

  @Override
  public int ip_address_to_ip_id(String ip_address) {
    int ip_id = this.ipDAO.ip_address_to_ip_id(ip_address);
    return ip_id;
  }

  public int createJoinIPRecord(IpVO ipVO) {
    return this.ipDAO.create(ipVO);
  }

  @Override
  public int countAllJoinIPRecord() {
    // TODO Auto-generated method stub
    return this.ipDAO.countAllJoinIPRecord();
  }

  @Override
  public int countALLBlockedIPRecord() {
    // TODO Auto-generated method stub
    return this.ipDAO.countALLBlockedIPRecord();
  }

  @Override
  public int countALLIpConnectLog() {
    // TODO Auto-generated method stub
    return this.ipDAO.countALLIpConnectLog();

  }

  @Override
  public int countALLSuccessIpConnectLog() {
    // TODO Auto-generated method stub
    return this.ipDAO.countALLSuccessIpConnectLog();
  }

  @Override
  public int countALLFailedIpConnectLog() {
    // TODO Auto-generated method stub
    return this.ipDAO.countALLFailedIpConnectLog();
  }

  @Override
  public int countALLMemberConnect() {
    // TODO Auto-generated method stub
    return this.ipDAO.countALLMemberConnect();
  }

  @Override
  public int countALLStatusIsNFromMemberConnect() {
    // TODO Auto-generated method stub
    return this.ipDAO.countALLStatusIsNFromMemberConnect();
  }

}
