package dev.mvc.member;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

public interface MemberProcInter {
  /**
   * 중복 아이디 검사
   * @param id
   * @return 중복 아이디 갯수
   */
  public int checkID(String member_id);
  
  /**
   * 회원 가입
   * @param memberVO
   * @return 추가한 레코드 갯수
   */
  public int create(MemberVO memberVO);

  /**
   * 회원 전체 목록
   * @return
   */
  public ArrayList<MemberVO> list();

  /**
   * member_uuid로 회원 정보 조회
   * @param member_uuid
   * @return
   */
  public MemberVO read(int member_uuid);

  /**
   * 수정 처리
   * @param memberVO
   * @return
   */
  public int update(MemberVO memberVO);
 
  /**
   * 회원 삭제 처리
   * @param member_uuid
   * @return
   */
  public int delete(int member_uuid);
  
  /**
   * 로그인 처리
   */
  public int login(HashMap<String, Object> map);
  
  /**
   * 현재 패스워드 검사
   * @param map
   * @return 0: 일치하지 않음, 1: 일치함
   */
  public int pwd_check(HashMap<String, Object> map);
  
  /**
   * 패스워드 변경
   * @param map
   * @return 변경 시도 시 결과(tool.PWD_UPDATE_SUCCESS / tool.PWD_UPDATE_FAIL) 리턴
   */
  public String pwd_update(HashMap<String, Object> map);
  
  /**
   * 아이디 중복 체크
   */
  public int check_id_duplicate(String member_id);
  
  
   /**
    * @Author : soldesk
    * @Date : 2025. 6. 13.
    * @Method : readMemberVOByID
    * @use :  아이디로 해당 레코드의 member_id 를 가져오기 위해 사용
    * @return : return member_id;
   */
  public MemberVO readMemberVOByID(String member_id);
  
   /**
    * @Author : soldesk
    * @Date : 2025. 6. 13.
    * @Method : find_member_id_from_email
    * @use : 이메일을 통해 해당 이메일을 사용 하고 있는 아이디들을 리스트 형태로 가져옴
    * @return : return ArrayList<int member_id>
   */
  public ArrayList<String> find_member_id_from_email(String email);
  
  public String make_new_pwd(String member_id);
  
  public int check_password_exist(HashMap<String, Object> map);
  
  public void pwd_encryption(Map map);
  
  
  public List<MemberVO> selectContactMemberListToContact(List<Integer> uuidList);
  
  
  public List<Map<String, Object>> search_paging(Map<String, Object> map, int now_page, int record_per_page, int type);
  
  public ArrayList<Integer> selectMemberIDListFromMemberStatusIsInactive();
  public ArrayList<Integer> selectMemberIDListFromMemberStatusIsActive();
  public ArrayList<Integer> selectMemberIDListFromMemberToggleIsY();
  
  public ArrayList<Integer> selectMemberUUIDIsAdAgreeY();
  
  /*
   * member_uuid 를 통해 회원 전화번호만 조회
   */
  public String selectMemberPhoneNumFromMemberUUID(int member_uuid);
  
  /*
   * 현재 접속자가 회원인지 비회원 인지 확인
   * 회원인 경우(로그인 되어 있는 경우) Tool.NON_MEMBER 리턴
   * 비회원(로그인이 되어 있지 않은 경우) Tool.MEMBER 리턴
   */
  
  public String isMemberFromSession(HttpSession session);
  
//총 회원수 조회
  public int countTotalMemberCount();
  
  //이 달 가입 회원수 조회
  public int countMonthMemberCount();
  
  public String selectEmailFromMemberUUID(int member_uuid);

}
