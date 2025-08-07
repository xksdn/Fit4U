package dev.mvc.staff_log;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("dev.mvc.staff_log.Staff_logProc")
public class Staff_logProc implements Staff_logProcInter {

  @Autowired
  private Staff_logDAOInter staff_logDAO;
  
  @Override
  public int create(Staff_logVO staff_logVO) {
    int cnt =this.staff_logDAO.create(staff_logVO);
    return cnt;
  }

  @Override
  public ArrayList<Staff_logVO> list() {
    ArrayList<Staff_logVO> list=this.staff_logDAO.list();
    return list;
  }

  @Override
  public Staff_logVO read(String staff_login_ip) {
    Staff_logVO staff_logVO=this.staff_logDAO.read(staff_login_ip);
    return staff_logVO;
  }

  @Override
  public int delete(String staff_login_ip) {
    int cnt =this.staff_logDAO.delete(staff_login_ip);
    return cnt;
  }

}
