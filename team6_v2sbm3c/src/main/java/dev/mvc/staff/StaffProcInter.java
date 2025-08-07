package dev.mvc.staff;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface StaffProcInter {
  /**
   * 아이디 중복 조회
   * @param staff_id
   * @return
   */
  public int checkID(String staff_id);
  
  /**
   * 관리자 등록
   * @param staffVO
   * @return
   */
  public int create(StaffVO staffVO);
  
  /**
   * 관리자 목록
   * @return
   */
  public ArrayList<StaffVO> list();
  
  /**
   * 관리자 조회
   * @param staff_uuid
   * @return
   */
  public StaffVO read(int staff_uuid);
  
  /**
   * 관리자 정보 수정
   * @param staffVO
   * @return
   */
  public int update(StaffVO staffVO);
  
  /**
   * 관리자 계정 삭제
   * @param staff_uuid
   * @return
   */
  public int delete(int staff_uuid);
  
  /**
   * 관리자 로그인
   * @param map
   * @return
   */
  public int login(HashMap<String, Object> map);
  
  /**
   * 관리자 비밀번호 확인
   * @param map
   * @return
   */
  public int pwd_check(HashMap<String, Object> map);
  
  /**
   * 관리자 비밀번호 변경
   * @param map
   * @return
   */
  public int pwd_update(HashMap<String, Object> map);
  
  public int manager_exist_from_NameAndPhonenum(String manager_name, String manager_phone);
  
  public void pwd_encryption(Map map);
  
  public int selectStaffUUIDFromStaffID(String staff_id);
  
}
