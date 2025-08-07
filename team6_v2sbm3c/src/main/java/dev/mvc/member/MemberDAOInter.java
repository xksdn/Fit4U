package dev.mvc.member;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface MemberDAOInter {
  /**
   * 아이디 중복 조회
   * @param member_id
   * @return 중복 아이디 갯수
   */
  public int checkID(String member_id);
  
  /**
   * 회원가입
   * @param memberVO
   * @return 추가한 레코드 갯수
   */
  public int create(MemberVO memberVO);
  
  /**
   * 목록
   * @return
   */
  public ArrayList<MemberVO> list();
  
  /**
   * 조회
   * @param member_uuid
   * @return 조회된 레코드 갯수
   */
  public MemberVO read(int member_uuid);
  
  /**
   * 수정
   * @param memberVO
   * @return 수정된 레코드 갯수
   */
  public int update(MemberVO memberVO);
  
  /**
   * 삭제
   * @param member_uuid
   * @return 삭제된 레코드 갯수
   */
  public int delete(int member_uuid);
  
  /**
   * 로그인
   * @param map
   * @return 로그인 성공 여부
   */
  public int login(HashMap<String, Object> map);
  
  /**
   * 패스워드 일치 체크
   * @param map
   * @return  패스워드 일치 여부
   */
  public int pwd_check(HashMap<String, Object> map);
  
  /**
   * 패스워드 변경
   * @param map
   * @return 패스워드 변경 여부
   */
  public int pwd_update(HashMap<String, Object> map);
  
  /**
   * 아이디 중복 체크
   */
  public int check_id_duplicate(String member_id);
  
  /*
   * 아이디로 멤버 정보 가져오기
   */
  public MemberVO readMemberVOByID(String member_id);
  
  /*
   * 이메일로 가입 된 계정의 아이디(여러 개 일 수도 있음) 가져오기
   */  
  public ArrayList<String> find_member_id_from_email(String email);
  
  public int changePwdFromMemberuuid(int member_uuid);
  
  public int member_id_to_member_uuid(String member_id);
  
  /*
   * 아이디 생성 또는 비밀번호 변경 시 비밀번호 기록 테이블에 저장
   */
  public int create_member_pwd_history(MemberPwdHistoryVO memberPwdHistoryVO);
  
  /*
   * history_id 를 통해 MEMBER_PASSWORD_HISTORY 레코드 검색
   */
  public MemberPwdHistoryVO read_member_pwd_history_from_history_id(String pwd_history_id);
  
  /*
   * 사용 중인 비밀번호가 3개월 이상 사용 하였는지 확인  1이상 이면 변경 필요, 0이면 변경 X
   */
  public int check_password_over_3_month(HashMap<String, Object> map);
  
  /*
   * 비밀 번호 변경시 pwd_member_use(현재 사용중) 컬럼을 N으로 변경 하기 위함
   */
  public int pwd_member_use_to_N(int pwd_history_id);
  
  /*
   * 비밀 번호 변경 시 기존에 사용한 적이 있었는지 검사하기 위함
   */
  public int check_password_exist(HashMap<String, Object> map);
  
  /*
   *  사용 중인 패스워드의 id를 가져옴(ArrayList<integer>로 가져오는 이유는 오류 때문에 pwd_member_use=Y 인 
   *  history_id 가 두개 일 수도 있어서.
   */
  public ArrayList<Integer> getCurrentPasswordToHistoryId(int memeber_uuid);
  
  /*
   * 검색 갯수
   */
  public int list_search_count(String word);
  
  
  /*
   * member_id 나 nickname으로 회원 목록 페이징
   */
  
  public ArrayList<MemberVO> list_by_nickname_search_paging(Map<String, Object> map);
  
  public List<MemberVO> selectContactMemberListToContact(List<Integer> uuidList);
  
  public int updateMemberToggle(Map map);
  
  public ArrayList<Integer> selectMemberIDListFromMemberStatusIsInactive();
  
  public ArrayList<Integer> selectMemberIDListFromMemberStatusIsActive();
  
  public ArrayList<Integer> selectMemberIDListFromMemberToggleIsY();
  
  /*
   * 검색 및 페이징에 처리되는 함수
   */
  public List<Map<String, Object>> member_search_paging(Map<String, Object> map);
  public List<Map<String, Object>>pwd_history_search_paging(Map map);
  
  /*
   * 페이징 보조 함수
   */
  public int count_member_record(Map map);
  public int count_pwd_history_record(Map map);
  
  /*
   * 리스트에서 수정 할 때 nickname, email, phone_num 만을 업데이트 하기 위한 함수
   */
  public int updateMemberRecordFromVO(MemberVO memberVO);
  
  //광고 수신 동의한 인원들 UUID 가져옴
  public ArrayList<Integer> selectMemberUUIDIsAdAgreeY();
  
  
  // member_uuid 로 회원 전화번호만을 조회
  public String selectMemberPhoneNumFromMemberUUID(int member_uuid);
  
  
  //총 회원수 조회
  public int countTotalMemberCount();
  
  //이 달 가입 회원수 조회
  public int countMonthMemberCount();
  
  public String selectEmailFromMemberUUID(int member_uuid);
  
}


