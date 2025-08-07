package dev.mvc.member_info;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("dev.mvc.member_info.Member_infoProc")
public class Member_infoProc implements Member_infoProcInter {
  
  @Autowired
  private Member_infoDAOInter member_infoDAO;

  @Override
  public int create(Member_infoVO member_infoVO) {
    int cnt=this.member_infoDAO.create(member_infoVO);
    return cnt;
  }
  @Override
  public Member_infoVO read(int member_uuid) {
    Member_infoVO member_infoVO = this.member_infoDAO.read(member_uuid);
    return member_infoVO;
  }

  @Override
  public int update(Member_infoVO member_infoVO) {
    int cnt = this.member_infoDAO.update(member_infoVO);
    return cnt;
  }

  

}
