package dev.mvc.log;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dev.mvc.ip.IpDAOInter;
import dev.mvc.staff.StaffDAOInter;
import dev.mvc.staff_log.Staff_logVO;
import jakarta.servlet.http.HttpSession;

@Component("dev.mvc.log.LogProc")
public class LogProc implements LogProcInter {
  
  @Autowired
  private LogDAOInter logDAOInter;
  
  @Autowired
  private IpDAOInter ipDAOInter;
  
  @Autowired
  private StaffDAOInter staffDAOInter;
  
      /**
       * @Author : soldesk
       * @Date : 2025. 6. 13.
       * @Method : LoggedIn
       * @use : 로그인 될 때 member_login_log 에 기록하기 위한 함수
       * @return : member_login_log에 insert 된 레코드의 primary key를 리턴;
       */
  @Override
  public int LoggedIn(String member_id, String ip_address) {
    
    //테스트 계정은 임시 통과
    if(member_id.equalsIgnoreCase("user2")) {
      ip_address = "121.78.128.113";
    }
    
    int member_uuid = this.ipDAOInter.member_id_to_member_uuid(member_id);
    int ip_id = this.ipDAOInter.ip_address_to_ip_id(ip_address);
    
    HashMap<String, Object> map = new HashMap<>();
    
    map.put("member_uuid", member_uuid);
    map.put("ip_id", ip_id);
    
    int member_connect_id = this.logDAOInter.find_memeber_connect_id_from_member_uuid_and_ip_id(map);
    
    LoginLogVO loginLogVO = new LoginLogVO();
    
    loginLogVO.setMember_connect_id(member_connect_id);
    
    this.logDAOInter.LoggedIn(loginLogVO);
    
    return loginLogVO.getLogin_log_id();
  }

  @Override
  public int LoggedOut(int login_log_id) {
    
    int cnt = this.logDAOInter.LoggedOut(login_log_id);
    return cnt;
  }
  
  @Override 
  public int StaffLoggedIn(String staff_id, String staff_login_ip) {
    int staff_uuid = this.staffDAOInter.selectStaffUUIDFromStaffID(staff_id);
    
    Staff_logVO staff_logVO = new Staff_logVO();
    staff_logVO.setStaff_uuid(staff_uuid);
    staff_logVO.setStaff_login_ip(staff_login_ip);
    
    this.logDAOInter.staffLoggedIn(staff_logVO);
    
    return staff_logVO.getStaff_log_uuid();
  }

  @Override
  public int countALLMemberLoginlog() {
    // TODO Auto-generated method stub
    return this.logDAOInter.countALLMemberLoginlog();
  }

  @Override
  public int countALLTodayMemberLoginlog() {
    // TODO Auto-generated method stub
    return this.logDAOInter.countALLTodayMemberLoginlog();
  }
  

}
