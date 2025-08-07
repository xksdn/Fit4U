package dev.mvc.member_info;

public interface Member_infoDAOInter {
  
  /**
   * 등록
   */
  public int create(Member_infoVO member_infoVO);
  /**
   * 회원 신체정보 조회
   * @param member_uuid
   * @return
   */
  public Member_infoVO read(int member_uuid);
  
  /**
   * 회원 신체정보 수정
   * @param member_infoVO
   * @return
   */
  public int update(Member_infoVO member_infoVO);
}
