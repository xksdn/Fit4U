package dev.mvc.member;

import dev.mvc.tool.Security;
import dev.mvc.tool.Tool;
import jakarta.servlet.http.HttpSession;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("dev.mvc.member.MemberProc")
public class MemberProc implements MemberProcInter {

  @Autowired
  private Security security;

  @Autowired
  private MemberDAOInter memberDAO;

  @Override
  public int checkID(String member_id) {
    int cnt = this.memberDAO.checkID(member_id);
    return cnt;
  }

  @Override
  public int create(MemberVO memberVO) {

    memberVO.setMember_pwd(security.aesEncode(memberVO.getMember_pwd()));
    int cnt = this.memberDAO.create(memberVO);

    if (cnt == 1) {
      memberVO = memberDAO.readMemberVOByID(memberVO.getMember_id());

      MemberPwdHistoryVO pwdhistoryVO = new MemberPwdHistoryVO(memberVO.getMember_uuid(), memberVO.getMember_pwd(), "Y",
          "AES/CBC/PKCS5Padding");

      this.memberDAO.create_member_pwd_history(pwdhistoryVO);

    }

    return cnt;
  }

  @Override
  public ArrayList<MemberVO> list() {
    ArrayList<MemberVO> list = this.memberDAO.list();
    return list;
  }

  @Override
  public MemberVO read(int member_uuid) {
    MemberVO memberVO = this.memberDAO.read(member_uuid);
    return memberVO;
  }

  @Override
  public int update(MemberVO memberVO) {
    int cnt = this.memberDAO.update(memberVO);
    return cnt;
  }

  @Override
  public int delete(int member_uuid) {
    int cnt = this.memberDAO.delete(member_uuid);
    return cnt;
  }

  @Override
  public int login(HashMap<String, Object> map) {

    pwd_encryption(map);

    int cnt = this.memberDAO.login(map);

    return cnt;
  }

  @Override
  public int pwd_check(HashMap<String, Object> map) {

    System.out.println("map : " + map);

    pwd_encryption(map);

    System.out.println("map : " + map);

    int cnt = this.memberDAO.pwd_check(map);
    return cnt;
  }

  @Override
  public String pwd_update(HashMap<String, Object> map) {

    pwd_encryption(map);

    int member_uuid = (int) map.get("member_uuid");
    String member_pwd = (String) map.get("member_pwd");

    int exist_flag = check_password_exist(map);

    System.out.println("exist_flag : " + exist_flag);

    if (exist_flag == 1) {
      return Tool.PWD_UPDATE_FAIL;
    }

    ArrayList<Integer> pwd_history_id_list = this.memberDAO.getCurrentPasswordToHistoryId(member_uuid);

    if (pwd_history_id_list.size() > 0) {
      for (int history_id : pwd_history_id_list) {
        pwd_member_use_to_N(history_id);
      }
    }

    int create_flag = create_pwd_history(member_uuid, member_pwd);

    if (create_flag == 0) {
      return Tool.PWD_UPDATE_FAIL;
    }

    int update_flag = this.memberDAO.pwd_update(map);

    if (update_flag == 0) {
      return Tool.PWD_UPDATE_FAIL;
    }

    return Tool.PWD_UPDATE_SUCCESS;

  }

  /**
   * @Author : soldesk
   * @Date : 2025. 6. 13.
   * @Method : pwd_encryption
   * @param : Map, map 에 반드시 member_pwd 가 포함 되어 있어야함
   * @use : 패스워드를 보안화 하기 위해 사용 되는 함수, (중요)map의 들어있는 암호는 자동으로 암호화 된 패스워드로
   *      변경됨!!!!!!!!
   */
  @Override
  public void pwd_encryption(Map map) {
    String encrypted_pwd = security.aesEncode((String) map.get("member_pwd"));
    map.put("member_pwd", encrypted_pwd);
  }

  /**
   * @Author : 김두교
   * @Date : 2025. 6. 27.
   * @Method : create_pwd_history
   * @use : 사용자 계정을 생성 하거나, 비밀번호 변경 시 비밀번호를 DB에 저장하기 위함
   * @return : return success_flag , 1: 생성 완료 / 0: 생성 실패;
   */
  public int create_pwd_history(int memeber_uuid, String member_new_pwd) {
    // 사용자 비밀번호 기록 DB에 저장
    MemberPwdHistoryVO pwdhistoryVO = new MemberPwdHistoryVO(memeber_uuid, member_new_pwd, "Y", "AES/CBC/PKCS5Padding");

    int success_flag = this.memberDAO.create_member_pwd_history(pwdhistoryVO);

    return success_flag;
  }

  /**
   * @Author : 김두교
   * @Date : 2025. 6. 27.
   * @Method : pwd_member_use_to_N
   * @use : 비밀번호 변경 시 비밀번호 기록 테이블의 pwd_member_use(사용중) 컬럼을 N으로 변경하기 위함
   * @return : return success_flag 1: 성공/ 0: 실패
   */
  public int pwd_member_use_to_N(int pwd_history_id) {
    int success_flag = this.memberDAO.pwd_member_use_to_N(pwd_history_id);
    return success_flag;
  }

  /**
   * @Author : soldesk
   * @Date : 2025. 6. 27.
   * @Method : check_password_exist
   * @use : 비밀번호 변경 시 기존에 사용한 적이 있었는 지 검사
   * @return : return exist_flag 1: 사용한적 있음 / 0: 사용한 적 없음;
   */
  @Override
  public int check_password_exist(HashMap<String, Object> map) {
    int exist_flag = this.memberDAO.check_password_exist(map);
    return exist_flag;
  }

  @Override
  public int check_id_duplicate(String member_id) {
    /**
     * @Author : soldesk
     * @Date : 2025. 6. 19.
     * @Method : check_id_duplicate
     * @return : return 0;
     * 
     */

    int cnt = this.memberDAO.check_id_duplicate(member_id);
    return cnt;
  }

  @Override
  public MemberVO readMemberVOByID(String member_id) {
    /**
     * @Author : soldesk
     * @Date : 2025. 6. 19.
     * @Method : readMemberVOByID
     * @use : member_id 로 memberVO를 읽음(member_id가 후보키라 가능)
     * @return : return MemberVO;
     */
    MemberVO memberVO = this.memberDAO.readMemberVOByID(member_id);
    return memberVO;
  }

  @Override
  public ArrayList<String> find_member_id_from_email(String email) {
    /**
     * @Author : soldesk
     * @Date : 2025. 6. 23.
     * @Method : read_member_id_from_email
     * @use : 해당 email로 가입 된 아이디들을 가져옴(이메일은 중복이 되기 때문에 id가 여러가 나올 수 있음)
     * @return : return ArrayList<String(member id1, member id2,,,)>
     */
    ArrayList<String> list = this.memberDAO.find_member_id_from_email(email);
    return list;

  }

  @Override
  public String make_new_pwd(String member_id) {
    /**
     * @Author : soldesk
     * @Date : 2025. 6. 23.
     * @Method : make_new_pwd
     * @use : 새로운 패스워드를 생성하고, DB 업데이트 및 해당 비밀번호를 리턴
     * @return : return null;
     */

    String new_pwd = generateRandomPassword();

    HashMap<String, Object> map = new HashMap<>();
    map.put("member_pwd", new_pwd);
    map.put("member_uuid", this.memberDAO.member_id_to_member_uuid(member_id));

    pwd_encryption(map);

    this.memberDAO.pwd_update(map);

    return new_pwd;
  }

  /**
   * @Author : soldesk
   * @Date : 2025. 6. 13.
   * @Method : generateRandomPassword
   * @use : 새로운 패스워드를 만들기 위한 랜덤 기반 생성 함수, 특수문자(1개), 문자(1개 이상), 숫자(1개 이상) 반드시 포함해서
   *      8~12글자 비밀번호 생성
   * @return : return new_Password;
   */
  public String generateRandomPassword() {
    SecureRandom random = new SecureRandom();

    String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    String digits = "0123456789";
    String specialChars = "!@#$%^&*()-_=+[]{};:,.<>?";

    // 최소 하나씩은 넣기
    List<Character> passwordChars = new ArrayList<>();
    passwordChars.add(letters.charAt(random.nextInt(letters.length())));
    passwordChars.add(digits.charAt(random.nextInt(digits.length())));
    passwordChars.add(specialChars.charAt(random.nextInt(specialChars.length())));

    // 총 길이 랜덤 (8~12)
    int totalLength = 8 + random.nextInt(5); // 8~12

    // 남은 자리 수 계산 (3개는 이미 넣었음)
    int remainingLength = totalLength - passwordChars.size();

    // 나머지는 영문자나 숫자 중 랜덤하게 채우되, 특수문자는 더 이상 포함하지 않음
    String allChars = letters + digits;
    for (int i = 0; i < remainingLength; i++) {
      passwordChars.add(allChars.charAt(random.nextInt(allChars.length())));
    }

    // 문자 섞기
    Collections.shuffle(passwordChars);

    // 리스트를 문자열로 변환
    StringBuilder password = new StringBuilder();
    for (char c : passwordChars) {
      password.append(c);
    }

    return password.toString();
  }

  @Override
  public List<Map<String, Object>> search_paging(Map<String, Object> map, int now_page, int record_per_page, int type) {
    int start_num = ((now_page - 1) * record_per_page) + 1;
    int end_num = (start_num + record_per_page) - 1;

    map.put("start_num", start_num);
    map.put("end_num", end_num);

    if (type == Tool.LIST_TYPE_PWD_HISTORY) {
      return this.memberDAO.pwd_history_search_paging(map);
    }
    return new ArrayList<>(); // fallback
  }

  @Override
  public List<MemberVO> selectContactMemberListToContact(List<Integer> uuidList) {

    List<MemberVO> selected_memberVO_list = this.memberDAO.selectContactMemberListToContact(uuidList);

    return selected_memberVO_list;
  }

  @Override
  public ArrayList<Integer> selectMemberIDListFromMemberStatusIsInactive() {
    return this.memberDAO.selectMemberIDListFromMemberStatusIsInactive();
  }

  @Override
  public ArrayList<Integer> selectMemberIDListFromMemberStatusIsActive() {
    return this.memberDAO.selectMemberIDListFromMemberStatusIsActive();
  }

  @Override
  public ArrayList<Integer> selectMemberIDListFromMemberToggleIsY() {
    return this.memberDAO.selectMemberIDListFromMemberToggleIsY();
  }

  @Override
  public ArrayList<Integer> selectMemberUUIDIsAdAgreeY() {
    return this.memberDAO.selectMemberUUIDIsAdAgreeY();
  }

  @Override
  public String selectMemberPhoneNumFromMemberUUID(int member_uuid) {
    return this.memberDAO.selectMemberPhoneNumFromMemberUUID(member_uuid);
  }

  @Override
  public String isMemberFromSession(HttpSession session) {

    Object memberUuidObj = session.getAttribute("member_uuid");

    if (memberUuidObj == null) {
      return Tool.NON_MEMBER;
    } else {
      return Tool.MEMBER;
    }

  }

  @Override
  public int countTotalMemberCount() {
    // TODO Auto-generated method stub
    return this.memberDAO.countTotalMemberCount();
  }

  @Override
  public int countMonthMemberCount() {
    // TODO Auto-generated method stub
    return this.memberDAO.countMonthMemberCount();
  }

  @Override
  public String selectEmailFromMemberUUID(int member_uuid) {
    // TODO Auto-generated method stub
    return this.memberDAO.selectEmailFromMemberUUID(member_uuid);
  }

}
