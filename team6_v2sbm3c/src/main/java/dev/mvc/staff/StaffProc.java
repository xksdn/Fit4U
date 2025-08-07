package dev.mvc.staff;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dev.mvc.tool.Security;

@Component("dev.mvc.staff.StaffProc")
public class StaffProc implements StaffProcInter {

  @Autowired
  private StaffDAOInter staffDAO;
  
  @Autowired
  private Security security;

  @Override
  public int checkID(String staff_id) {
    int cnt = this.staffDAO.checkID(staff_id);
    return cnt;
  }

  @Override
  public int create(StaffVO staffVO) {
    int cnt = this.staffDAO.create(staffVO);
    return cnt;
  }

  @Override
  public ArrayList<StaffVO> list() {
    ArrayList<StaffVO> list = this.staffDAO.list();
    return list;
  }

  @Override
  public StaffVO read(int staff_uuid) {
    StaffVO staffVO = this.staffDAO.read(staff_uuid);
    return staffVO;
  }

  @Override
  public int update(StaffVO staffVO) {
    int cnt = this.staffDAO.update(staffVO);
    return cnt;
  }

  @Override
  public int delete(int staff_uuid) {
    int cnt = this.staffDAO.delete(staff_uuid);
    return cnt;
  }

  @Override
  public int login(HashMap<String, Object> map) {
    
    pwd_encryption(map);
    
    int cnt = this.staffDAO.login(map);
    
    return cnt;
  }

  @Override
  public int pwd_check(HashMap<String, Object> map) {
    int cnt = this.staffDAO.pwd_check(map);
    return cnt;
  }

  @Override
  public int pwd_update(HashMap<String, Object> map) {
    int cnt = this.staffDAO.pwd_update(map);
    return cnt;
  }

  @Override
  public int manager_exist_from_NameAndPhonenum(String manager_name, String manager_phone) {
    HashMap <String, String> map = new HashMap<>();
    map.put("manager_name", manager_name);
    map.put("manager_phone", manager_phone);
    
    int cnt = this.staffDAO.manager_exist_from_NameAndPhonenum(map);
    return cnt;
  }
  
  @Override
  public void pwd_encryption(Map map) {
    String encrypted_pwd = security.aesEncode((String) map.get("staff_pwd"));
    map.put("staff_pwd", encrypted_pwd);
  }
  
  @Override
  public int selectStaffUUIDFromStaffID(String staff_id) {
    int staff_uuid = this.staffDAO.selectStaffUUIDFromStaffID(staff_id);
    return staff_uuid;
  }

}
