package dev.mvc.member;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.mvc.contents.Contents;
import dev.mvc.contents.ContentsVO;
import dev.mvc.exercise.ExerciseProc;
import dev.mvc.exercise.ExerciseProcInter;
import dev.mvc.food.FoodProcInter;
import dev.mvc.ip.IpProcInter;
import dev.mvc.ip.IpVO;
import dev.mvc.log.LogProcInter;
import dev.mvc.member_info.Member_info;
import dev.mvc.member_info.Member_infoProcInter;
import dev.mvc.member_info.Member_infoVO;
import dev.mvc.report.ReportProcInter;
import dev.mvc.report.ReportVO;
import dev.mvc.tool.EmailCerification;
import dev.mvc.tool.Security;
import dev.mvc.tool.Tool;
import dev.mvc.tool.Upload;
import groovyjarjarantlr4.v4.parse.ANTLRParser.exceptionGroup_return;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RequestMapping("/member")
@Controller
public class MemberCont {
  @Autowired
  @Qualifier("dev.mvc.member.MemberProc") // @Service("dev.mvc.member.MemberProc")
  private MemberProcInter memberProc;

  @Autowired
  @Qualifier("dev.mvc.member_info.Member_infoProc")
  private Member_infoProcInter member_infoProc;

  @Autowired
  @Qualifier("dev.mvc.ip.IpProc") // @Service("dev.mvc.member.MemberProc")
  private IpProcInter ipProc;

  @Autowired
  @Qualifier("dev.mvc.log.LogProc")
  private LogProcInter logProc;

  @Autowired
  private ExerciseProcInter exerciseProc;
  
  @Autowired
  private ReportProcInter reportProc;
  
  @Autowired
  private FoodProcInter foodProc;

  private EmailCerification emailCerification;

  private static HashMap<String, String> cerification_code_list;

  /** 블럭당 페이지 수, 하나의 블럭은 10개의 페이지로 구성됨 */
  public int page_per_block = 10;

  public MemberCont(EmailCerification emailCerification) {
    this.emailCerification = emailCerification;
    System.out.println("-> MemberCont created.");
  }

  @GetMapping(value = "/test2") // http://localhost:9091/member/create
  public String test2(Model model) {

    model.addAttribute("code", Tool.MEMBER_CREATE_FAIL);
    return "msg";
  }

  /**
   * 회원 가입 폼
   */
  @GetMapping(value = "/create") // http://localhost:9091/member/create
  public String create_form(Model model, @ModelAttribute("memberVO") MemberVO memberVO) {

    return "member/create"; // /template/member/create.html
  }

  /*
   * 로그인에 사용 되는 함수 블록 시작
   * -------------------------------------------------------------------------
   */

  /*
   * 아이디 중복 검사
   */
  @PostMapping(value = "/checkId")
  @ResponseBody
  public String checkId(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    // 중복 되는 아이디가 있는지 검사
    int check_duplicate = memberProc.check_id_duplicate((String) obj.get("member_id"));

    obj.put("cnt", check_duplicate);

    return obj.toString();
  }

  @PostMapping(value = "/sendCerificationCodeEmail")
  @ResponseBody
  public String sendCerificationCodeEmail(HttpSession session, @RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    // 유저 이메일
    String member_email = (String) obj.get("email");

    // 이메일 전송 성공 시 1, 이메일 전송 실패 시 0 리턴
    int send_success;

    try {
      String CerificationCode = emailCerification.send_CerificationEmail_to_member(member_email);
      session.setAttribute("CerificationCode", CerificationCode);
      System.out.println("CerificationCode : " + CerificationCode);
      send_success = 1;
    }

    catch (Exception e) {
      send_success = 0;
    }

    obj.put("send_success", send_success);

    System.out.println("send_success : " + send_success);

    return obj.toString();
  }

  /*
   * 사용자의 세션에 입력 되어있는 이메일 보안코드와 사용자가 입력한 보안코드를 비교
   */
  @PostMapping(value = "/checkEmailCode")
  @ResponseBody
  public String checkEmailCode(HttpSession session, @RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    String input_code = obj.getString("emailCode");
    String session_code = (String) session.getAttribute("CerificationCode");

    // 보안 코드 일치 시 result = 1, 일치하지 않을 시 result = 0
    int emailCode_result;

    if (input_code == session_code || input_code.equals(session_code) || session_code.equals(input_code)) {
      emailCode_result = 1;
      removeCerificationCode(session);
    }

    else {
      emailCode_result = 0;
    }

    obj.put("emailCode_result", emailCode_result);

    return obj.toString();
  }

  /**
   * 로그인 폼
   */
  @GetMapping(value = "/login")
  public String login_form(Model model, HttpServletRequest request, @ModelAttribute("memberVO") MemberVO memberVO) {

    // Cookie 관련 코드---------------------------------------------------------
    Cookie[] cookies = request.getCookies();
    Cookie cookie = null;

    String ck_member_id = ""; // id 저장
    String ck_pwd = ""; // id 저장 여부를 체크
    String ck_infoSave = ""; // passwd 저장

    if (cookies != null) { // 쿠키가 존재한다면
      for (int i = 0; i < cookies.length; i++) {
        cookie = cookies[i]; // 쿠키 객체 추출

        if (cookie.getName().equals("ck_member_id")) {
          ck_member_id = cookie.getValue();
          System.out.println("get mapping ck_member_id : " + ck_member_id);
        } else if (cookie.getName().equals("ck_pwd")) {
          ck_pwd = cookie.getValue();
          System.out.println("get mapping ck_pwd : " + ck_pwd);
        } else if (cookie.getName().equals("ck_infoSave")) {
          ck_infoSave = cookie.getValue();
          System.out.println("get mapping ck_infoSave : " + ck_infoSave);
        }
      }
    }

    model.addAttribute("ck_member_id", ck_member_id);
    model.addAttribute("ck_pwd", ck_pwd);
    model.addAttribute("ck_infoSave", ck_infoSave);

    return "member/login";
  }

  @PostMapping(value = "/login")
  public String login_proc(HttpSession session, HttpServletRequest request, HttpServletResponse response, Model model, RedirectAttributes ra,
      @RequestParam(value = "member_id", defaultValue = "") String member_id,
      @RequestParam(value = "member_pwd", defaultValue = "") String member_pwd,
      @RequestParam(value = "infoSave", defaultValue = "") String infoSave,
      @RequestParam(value = "url", defaultValue = "") String url) {

    String clientIp = getClientIp(request);
    request.getSession().setAttribute("clientIp", clientIp);

    String ip_check = ipProc.when_ip_joinned(clientIp, member_id);

    if (ip_check == "BLOCK" || ip_check.equals("BLOCK")) {
      model.addAttribute("code", Tool.IP_BLOCK);
      return "msg";
    } else if (ip_check == "REGISTER" || ip_check.equalsIgnoreCase("REGISTER")) {
      ra.addFlashAttribute("code", "login_fail");
      return "redirect:/member/login_msg";
    } else if (ip_check == "EMAIL" || ip_check.equals("EMAIL")) {
      String CerificationCode = emailCerification.send_CerificationEmail_to_member(member_id);
      session.setAttribute("CerificationCode", CerificationCode);

      MemberVO testmem = memberProc.readMemberVOByID(member_id);
      String email = testmem.getEmail();

      model.addAttribute("member_id", member_id);
      model.addAttribute("member_pwd", member_pwd);
      model.addAttribute("infoSave", infoSave);
      model.addAttribute("url", url);
      model.addAttribute("email", email);

      return "member/email_certfication";
    }

    HashMap<String, Object> map = new HashMap<String, Object>();
    map.put("member_id", member_id);
    map.put("member_pwd", member_pwd);

    int cnt = this.memberProc.login(map);

    if (cnt == 1 & (ip_check == "PASS" || ip_check.equals("PASS"))) {

//    logProc.LoggedIn(member_id, (String)session.getAttribute("clientIp"), session);
      // 로그인에 성공 시 해당 아이디와 아이피를 각각 member_uuid, ip_id로 변환 후 member_login_log레코드에 저장
      // 해당 레코드의 primary key를 세션에 저장 이후 로그 아웃 시 저장 된 primary key를 통해 로그 아웃 시간 업데이트
      int login_log_id = logProc.LoggedIn(member_id, clientIp);
      session.setAttribute("login_log_id", login_log_id);

      MemberVO memverVO = this.memberProc.readMemberVOByID(member_id);

      session.setAttribute("member_uuid", memverVO.getMember_uuid());
      session.setAttribute("member_id", memverVO.getMember_id()); // 시스템 변수와 중복됨, 권장하지 않음.
      session.setAttribute("nickname", memverVO.getNickname());

      // infoSave 가 체크 되어 있을 시 로그인에 사용 된 아이디와 비밀번호 저장
      if (infoSave.equals("Y")) { // id를 저장할 경우, Checkbox를 체크한 경우
        System.out.println("passed_infosave_Y");
        Cookie ck_member_id = new Cookie("ck_member_id", member_id);
        Cookie ck_pwd = new Cookie("ck_pwd", member_pwd);
        
        System.out.println("ck_member_id : " + ck_member_id );
        ck_member_id.setPath("/"); // root 폴더에 쿠키를 기록함으로 모든 경로에서 쿠기 접근 가능
        ck_member_id.setMaxAge(60 * 60 * 24 * 30); // 30 day, 초단위
        ck_pwd.setPath("/");
        ck_pwd.setMaxAge(60 * 60 * 24 * 30);
        response.addCookie(ck_member_id);
        response.addCookie(ck_pwd);
      } else { // N, id를 저장하지 않는 경우, Checkbox를 체크 해제한 경우
        Cookie ck_member_id = new Cookie("ck_member_id", "");
        Cookie ck_pwd = new Cookie("ck_pwd", "");
        ck_member_id.setPath("/");
        ck_member_id.setMaxAge(0);
        ck_pwd.setPath("/");
        ck_pwd.setMaxAge(0);
        response.addCookie(ck_member_id);
        response.addCookie(ck_pwd);
      }

      Cookie ck_infoSave = new Cookie("ck_infoSave", infoSave);
      ck_infoSave.setPath("/");
      ck_infoSave.setMaxAge(60 * 60 * 24 * 30);
      response.addCookie(ck_infoSave);

      if (url.length() > 0) { // 접속 요청이 있었는지 확인
        return "redirect:" + url; // redirect:/member/login_cookie_need?url=/cate/list_search
      } else {
        return "redirect:/";
      }
    } else {
      model.addAttribute("code", "login_fail");
      return "msg";
    }
  }

  /**
   * 로그인 폼
   */
  @GetMapping(value = "/login_msg")
  public String login_msg_form(Model model, @ModelAttribute("memberVO") MemberVO memberVO) {

    return "member/login_msg";
  }

  @PostMapping(value = "/login_msg")
  public String login_msg_proc(HttpSession session, HttpServletRequest request, HttpServletResponse response,
      Model model, @RequestParam(value = "member_id", defaultValue = "") String member_id,
      @RequestParam(value = "member_pwd", defaultValue = "") String member_pwd,
      @RequestParam(value = "infoSave", defaultValue = "") String infoSave,
      @RequestParam(value = "url", defaultValue = "") String url) {

    String clientIp = getClientIp(request);
    request.getSession().setAttribute("clientIp", clientIp);

    String ip_check = ipProc.when_ip_joinned(clientIp, member_id);

    if (ip_check == "BLOCK" || ip_check.equals("BLOCK")) {
      model.addAttribute("code", Tool.IP_BLOCK);
      return "msg";
    } else if (ip_check == "REGISTER" || ip_check.equalsIgnoreCase("REGISTER")) {
      model.addAttribute("code", Tool.NEED_REGISTER);
      return "msg";
    } else if (ip_check == "EMAIL" || ip_check.equals("EMAIL")) {
      String CerificationCode = emailCerification.send_CerificationEmail_to_member(member_id);
      session.setAttribute("CerificationCode", CerificationCode);

      MemberVO testmem = memberProc.readMemberVOByID(member_id);
      String email = testmem.getEmail();

      model.addAttribute("member_id", member_id);
      model.addAttribute("member_pwd", member_pwd);
      model.addAttribute("infoSave", infoSave);
      model.addAttribute("url", url);
      model.addAttribute("email", email);

      return "member/email_certfication";
    }

    HashMap<String, Object> map = new HashMap<String, Object>();
    map.put("member_id", member_id);
    map.put("member_pwd", member_pwd);

    int cnt = this.memberProc.login(map);

    if (cnt == 1 & (ip_check == "PASS" || ip_check.equals("PASS"))) {

//    logProc.LoggedIn(member_id, (String)session.getAttribute("clientIp"), session);
      // 로그인에 성공 시 해당 아이디와 아이피를 각각 member_uuid, ip_id로 변환 후 member_login_log레코드에 저장
      // 해당 레코드의 primary key를 세션에 저장 이후 로그 아웃 시 저장 된 primary key를 통해 로그 아웃 시간 업데이트
      int login_log_id = logProc.LoggedIn(member_id, clientIp);
      session.setAttribute("login_log_id", login_log_id);

      MemberVO memverVO = this.memberProc.readMemberVOByID(member_id);

      session.setAttribute("member_uuid", memverVO.getMember_uuid());
      session.setAttribute("member_id", memverVO.getMember_id()); // 시스템 변수와 중복됨, 권장하지 않음.
      session.setAttribute("nickname", memverVO.getNickname());

      // infoSave 가 체크 되어 있을 시 로그인에 사용 된 아이디와 비밀번호 저장
      if (infoSave.equals("Y")) { // id를 저장할 경우, Checkbox를 체크한 경우
        Cookie ck_id = new Cookie("ck_member_id", member_id);
        Cookie ck_pwd = new Cookie("ck_pwd", member_pwd);
        ck_id.setPath("/"); // root 폴더에 쿠키를 기록함으로 모든 경로에서 쿠기 접근 가능
        ck_id.setMaxAge(60 * 60 * 24 * 30); // 30 day, 초단위
        ck_pwd.setPath("/");
        ck_pwd.setMaxAge(60 * 60 * 24 * 30);
        response.addCookie(ck_id);
        response.addCookie(ck_pwd);
      } else { // N, id를 저장하지 않는 경우, Checkbox를 체크 해제한 경우
        Cookie ck_id = new Cookie("ck_id", "");
        Cookie ck_pwd = new Cookie("ck_pwd", "");
        ck_id.setPath("/");
        ck_id.setMaxAge(0);
        ck_pwd.setPath("/");
        ck_pwd.setMaxAge(0);
        response.addCookie(ck_id);
        response.addCookie(ck_pwd);
      }

      Cookie ck_infoSave = new Cookie("ck_infoSave", infoSave);
      ck_infoSave.setPath("/");
      ck_infoSave.setMaxAge(60 * 60 * 24 * 30);
      response.addCookie(ck_infoSave);

      if (url.length() > 0) { // 접속 요청이 있었는지 확인
        return "redirect:" + url; // redirect:/member/login_cookie_need?url=/cate/list_search
      } else {
        return "redirect:/";
      }
    } else {
      model.addAttribute("code", "login_fail");
      return "msg";
    }
  }

  /**
   * 로그인 폼
   */
  @GetMapping(value = "/login_msg2")
  public String login_msg2_form(Model model, @ModelAttribute("memberVO") MemberVO memberVO) {

    return "member/login_msg2";
  }

  @PostMapping(value = "/login_msg2")
  public String login_msg2_proc(HttpSession session, HttpServletRequest request, HttpServletResponse response,
      Model model, @RequestParam(value = "member_id", defaultValue = "") String member_id,
      @RequestParam(value = "member_pwd", defaultValue = "") String member_pwd,
      @RequestParam(value = "infoSave", defaultValue = "") String infoSave,
      @RequestParam(value = "url", defaultValue = "") String url) {

    String clientIp = getClientIp(request);
    request.getSession().setAttribute("clientIp", clientIp);

    String ip_check = ipProc.when_ip_joinned(clientIp, member_id);

    if (ip_check == "BLOCK" || ip_check.equals("BLOCK")) {
      model.addAttribute("code", Tool.IP_BLOCK);
      return "msg";
    } else if (ip_check == "REGISTER" || ip_check.equalsIgnoreCase("REGISTER")) {
      model.addAttribute("code", Tool.NEED_REGISTER);
      return "msg";
    } else if (ip_check == "EMAIL" || ip_check.equals("EMAIL")) {
      String CerificationCode = emailCerification.send_CerificationEmail_to_member(member_id);
      session.setAttribute("CerificationCode", CerificationCode);

      MemberVO testmem = memberProc.readMemberVOByID(member_id);
      String email = testmem.getEmail();

      model.addAttribute("member_id", member_id);
      model.addAttribute("member_pwd", member_pwd);
      model.addAttribute("infoSave", infoSave);
      model.addAttribute("url", url);
      model.addAttribute("email", email);

      return "member/email_certfication";
    }

    HashMap<String, Object> map = new HashMap<String, Object>();
    map.put("member_id", member_id);
    map.put("member_pwd", member_pwd);

    int cnt = this.memberProc.login(map);

    if (cnt == 1 & (ip_check == "PASS" || ip_check.equals("PASS"))) {

//    logProc.LoggedIn(member_id, (String)session.getAttribute("clientIp"), session);
      // 로그인에 성공 시 해당 아이디와 아이피를 각각 member_uuid, ip_id로 변환 후 member_login_log레코드에 저장
      // 해당 레코드의 primary key를 세션에 저장 이후 로그 아웃 시 저장 된 primary key를 통해 로그 아웃 시간 업데이트
      int login_log_id = logProc.LoggedIn(member_id, clientIp);
      session.setAttribute("login_log_id", login_log_id);

      MemberVO memverVO = this.memberProc.readMemberVOByID(member_id);

      session.setAttribute("member_uuid", memverVO.getMember_uuid());
      session.setAttribute("member_id", memverVO.getMember_id()); // 시스템 변수와 중복됨, 권장하지 않음.
      session.setAttribute("nickname", memverVO.getNickname());

      // infoSave 가 체크 되어 있을 시 로그인에 사용 된 아이디와 비밀번호 저장
      if (infoSave.equals("Y")) { // id를 저장할 경우, Checkbox를 체크한 경우
        Cookie ck_id = new Cookie("ck_member_id", member_id);
        Cookie ck_pwd = new Cookie("ck_pwd", member_pwd);
        ck_id.setPath("/"); // root 폴더에 쿠키를 기록함으로 모든 경로에서 쿠기 접근 가능
        ck_id.setMaxAge(60 * 60 * 24 * 30); // 30 day, 초단위
        ck_pwd.setPath("/");
        ck_pwd.setMaxAge(60 * 60 * 24 * 30);
        response.addCookie(ck_id);
        response.addCookie(ck_pwd);
      } else { // N, id를 저장하지 않는 경우, Checkbox를 체크 해제한 경우
        Cookie ck_id = new Cookie("ck_id", "");
        Cookie ck_pwd = new Cookie("ck_pwd", "");
        ck_id.setPath("/");
        ck_id.setMaxAge(0);
        ck_pwd.setPath("/");
        ck_pwd.setMaxAge(0);
        response.addCookie(ck_id);
        response.addCookie(ck_pwd);
      }

      Cookie ck_infoSave = new Cookie("ck_infoSave", infoSave);
      ck_infoSave.setPath("/");
      ck_infoSave.setMaxAge(60 * 60 * 24 * 30);
      response.addCookie(ck_infoSave);

      if (url.length() > 0) { // 접속 요청이 있었는지 확인
        return "redirect:" + url; // redirect:/member/login_cookie_need?url=/cate/list_search
      } else {
        return "redirect:/";
      }
    } else {
      model.addAttribute("code", "login_fail");
      return "msg";
    }
  }

  @GetMapping(value = "/logout")
  public String logout(HttpSession session, Model model) {

    if (session.getAttribute("login_log_id") != null) {
      logProc.LoggedOut((int) session.getAttribute("login_log_id"));
    }

    session.invalidate(); // 모든 세션 변수 삭제
    return "redirect:/";
  }

  @PostMapping(value = "/create")
  public String create_proc(Model model, HttpServletRequest request, RedirectAttributes ra, HttpSession session,
      @ModelAttribute("memberVO") MemberVO memberVO) {

    // memberProc.create 되면서 자동으로 비밀번호가 암호화가 되기 때문에,
    // 자동 로그인을 위해 필드에 사용자의 비밀번호를 저장

    String not_encryption_pwd = memberVO.getMember_pwd();
    int create_flag = this.memberProc.create(memberVO);
    
    System.out.println("memberVO:"+memberVO);
    
    Member_infoVO member_infoVO=new Member_infoVO();
    member_infoVO.setMember_uuid(memberVO.getMember_uuid());
    
    System.out.println("member_uuid:"+memberVO.getMember_uuid());
    
    this.member_infoProc.create(member_infoVO);
    

    String clientIp = getClientIp(request);
    request.getSession().setAttribute("clientIp", clientIp);

    this.ipProc.create_member_connect(memberVO.getMember_id(), clientIp, "이메일", "active");
    // 로컬에서 테스트 불가능,
    // this.ipProc.create_member_connect(memberVO.getMember_id(), clientIp, "이메일",
    // "active");

    String ip_check = ipProc.when_ip_joinned(clientIp, memberVO.getMember_id());

    if (ip_check == "BLOCK" || ip_check.equals("BLOCK")) {
      model.addAttribute("code", Tool.IP_BLOCK);
      return "msg";
    }

    // todo 회원가입시 바로 로그인 될 수 있게 수정 필요
    if (create_flag == 1) {
      ra.addAttribute("actionUrl", "/member/login");
      ra.addAttribute("member_id", memberVO.getMember_id());
      ra.addAttribute("member_pwd", not_encryption_pwd);
      return "redirect:/member/go-post";
    }

    else {
      model.addAttribute("code", Tool.MEMBER_CREATE_FAIL);
      return "msg";
    }

  }

  @PostMapping(value = "/email_to_login")
  public String check_cerification_code(HttpSession session, Model model, RedirectAttributes ra,
      @RequestParam(value = "member_id", defaultValue = "") String member_id,
      @RequestParam(value = "member_pwd", defaultValue = "") String member_pwd,
      @RequestParam(value = "infoSave", defaultValue = "") String infoSave,
      @RequestParam(value = "url", defaultValue = "") String url) {

//    ipProc.create_member_connect(member_id, "121.78.128.113", "이메일", "active");
    return "redirect:/member/login";
  }

  public String getClientIp(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("WL-Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getRemoteAddr();
    }
    return ip;
  }

  /*
   * 로그인에 사용 되는 함수 블록 끝
   * ------------------------------------------------------------------------
   */

  @GetMapping(value = "/emailCertification")
  public String emailCertification_form(HttpSession session, Model model,
      @RequestParam(value = "member_id", defaultValue = "") String member_id) {

    MemberVO memberVO = this.memberProc.readMemberVOByID(member_id);
    String email = memberVO.getEmail();

    model.addAttribute("member_id", member_id);
    model.addAttribute("email", email);

    return "member/email_certification";
  }

  @GetMapping(value = "/findId")
  public String find_id_form() {
    return "member/find_id_and_password";
  }

  @PostMapping(value = "/findId")
  @ResponseBody
  public String find_id_proc(@RequestBody String json_src) {

    JSONObject obj = new JSONObject(json_src);
    String email = obj.getString("email");

    // 이메일을 통해 해당 이메일로 가입 된 아이디(member_id)들을 가져옴(member_id가 여러 개 일 수도 있어서 리스트로
    // 가져와야함)
    ArrayList<String> member_id_list = this.memberProc.find_member_id_from_email(email);

    System.out.println("member_id_list : " + member_id_list);

    obj.put("member_id_list", member_id_list);

    return obj.toString();

  }

  @PostMapping(value = "/makeNewPwd")
  @ResponseBody
  public String make_new_pwd_proc(@RequestBody String json_src) {

    JSONObject obj = new JSONObject(json_src);

    String new_pwd = this.memberProc.make_new_pwd(obj.getString("member_id"));

    obj.put("new_pwd", new_pwd);

    return obj.toString();

  }

  @GetMapping("/go-post")
  public String redirectToPost(Model model, @RequestParam(value = "actionUrl", defaultValue = "") String actionUrl,
      @RequestParam Map<String, String> params) {

    model.addAttribute("actionUrl", actionUrl);
    model.addAttribute("params", params);

    return "autoPost";
  }

  public void removeCerificationCode(HttpSession session) {
    session.setAttribute("CerificationCode", "");
  }

  /**
   * 마이페이지로 이동
   * 
   * @param model
   * @param member_uuid
   * @return
   */
  @GetMapping("/mypage")
  public String mypage(Model model, HttpSession session) {
    int member_uuid = (Integer) session.getAttribute("member_uuid");
    
    MemberVO memberVO = this.memberProc.read(member_uuid);
    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);

    Map<String, Object> summary = exerciseProc.get_routine_summary(member_uuid);

    int routineCount = ((BigDecimal) summary.get("routine_count")).intValue();
    Date recentDate = (Date) summary.get("recent_date");
    
    ReportVO re_summary = reportProc.report_summary(member_uuid);
    
    System.out.println("re_summary : " + re_summary);
    
    int reportScore = re_summary.getGoal_score();
    Timestamp re_Date = re_summary.getCreate_at();
    
    Map<String, Object> foodData = foodProc.recent_food_summary(member_uuid);
    
    System.out.println("fooddata : " + foodData);;

    int kcalGoal = ((BigDecimal) foodData.get("daily_calorie_goal")).intValue();
    Date foodDate = (Date) foodData.get("food_date");

    model.addAttribute("memberVO", memberVO);
    model.addAttribute("member_infoVO", member_infoVO);
    model.addAttribute("routineCount", routineCount);
    model.addAttribute("recentDate", recentDate);
    model.addAttribute("reportScore", reportScore);
    model.addAttribute("re_Date", re_Date);
    model.addAttribute("kcalGoal", kcalGoal);
    model.addAttribute("foodDate", foodDate);

    return "member/mypage";
  }

  @GetMapping("/update")
  public String update(Model model, HttpSession session) {
    int member_uuid = (Integer) session.getAttribute("member_uuid");

    MemberVO memberVO = this.memberProc.read(member_uuid);

    model.addAttribute("memberVO", memberVO);

    return "member/update";
  }

  /**
   * 현재 패스워드 확인
   * 
   * @param session
   * @param current_passwd
   * @return pwd_check_flag, 1: 일치, 0: 불일치
   */
  @PostMapping(value = "/pwd_check")
  @ResponseBody
  public String pwd_check(HttpSession session, @RequestBody String json_src) {

    JSONObject src = new JSONObject(json_src); // String -> JSON

    String member_input_pwd = (String) src.get("member_pwd"); // 값 가져오기

    int member_uuid = (int) session.getAttribute("member_uuid"); // session에서 가져오기
    HashMap<String, Object> map = new HashMap<String, Object>();
    map.put("member_uuid", member_uuid);
    map.put("member_pwd", member_input_pwd);

    int pwd_check_flag = this.memberProc.pwd_check(map);

    JSONObject json = new JSONObject();
    json.put("pwd_check_flag", pwd_check_flag);

    return json.toString();
  }

  @PostMapping(value = "/pwd_exist")
  @ResponseBody
  public String pwd_exist(HttpSession session, @RequestBody String json_src) {

    JSONObject obj = new JSONObject(json_src);
    String new_pwd = obj.getString("new_pwd");

    HashMap<String, Object> map = new HashMap<>();
    map.put("member_uuid", session.getAttribute("member_uuid"));
    map.put("member_pwd", new_pwd);

    this.memberProc.pwd_encryption(map);

    System.out.println("map : " + map);

    int exist_flag = this.memberProc.check_password_exist(map);

    obj.put("exist_flag", exist_flag);

    return obj.toString();

  }

  @GetMapping(value = "/update_pwd")
  public String update_pwd_form(HttpSession session, Model model) {

    model.addAttribute("member_id", (String) session.getAttribute("member_id"));

    return "member/update_password";
  }

  @PostMapping(value = "/update_pwd")
  public String update_pwd_proc(HttpSession session, Model model,
      @RequestParam(name = "member_id", defaultValue = "") String member_id,
      @RequestParam(name = "new_member_pwd", defaultValue = "") String new_member_pwd) {

    HashMap<String, Object> map = new HashMap<>();
    map.put("member_uuid", session.getAttribute("member_uuid"));
    map.put("member_pwd", new_member_pwd);
    String result = this.memberProc.pwd_update(map);

    model.addAttribute("member_id", member_id);

    // 변경 성공
    if (result == Tool.PWD_UPDATE_SUCCESS || result.equals(Tool.PWD_UPDATE_SUCCESS)) {
      model.addAttribute("code", Tool.PWD_UPDATE_SUCCESS);
    }

    // 변경 실패
    else {
      model.addAttribute("code", Tool.PWD_UPDATE_FAIL);
    }
    return "msg";
  }

  @GetMapping(value = "/update_member")
  public String update_member(HttpSession session, Model model) {
    int member_uuid = (Integer) session.getAttribute("member_uuid");
    MemberVO memberVO = this.memberProc.read(member_uuid);

    model.addAttribute("memberVO", memberVO);

    return "member/update_member";
  }

  @PostMapping(value = "/update_member")
  public String update_member(HttpSession session, Model model,
      @RequestParam(value = "nickname", defaultValue = "") String nickname,
      @RequestParam(value = "email", defaultValue = "") String email,
      @RequestParam(value = "phone_num", defaultValue = "") String phone_num) {

    int member_uuid = (Integer) session.getAttribute("member_uuid");
    MemberVO memberVO = this.memberProc.read(member_uuid);

    memberVO.setNickname(nickname);
    memberVO.setEmail(email);
    memberVO.setPhone_num(phone_num);

    int cnt = this.memberProc.update(memberVO);

    if (cnt == 1) {
      model.addAttribute("code", "update_success");
      model.addAttribute("mname", memberVO.getNickname());
    } else {
      model.addAttribute("code", "update_fail");
    }

    model.addAttribute("cnt", cnt);

    return "msg";
  }

  @GetMapping(value = "/update_member_info")
  public String update_member_info(HttpSession session, Model model) {
    int member_uuid = (Integer) session.getAttribute("member_uuid");
    MemberVO memberVO = this.memberProc.read(member_uuid);
    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);

    model.addAttribute("memberVO", memberVO);
    model.addAttribute("member_infoVO", member_infoVO);

    return "member/update_member_info";
  }

  @PostMapping(value = "/update_member_info")
  public String update_member_info_proc(HttpServletRequest request, HttpSession session, Model model,
      RedirectAttributes ra, @ModelAttribute("member_infoVO") Member_infoVO member_infoVO,
      @RequestParam(value = "profile_photo") MultipartFile profilePhotoMF) {

    // 삭제할 파일 정보를 읽어옴, 기존에 등록된 레코드 저장용

    Member_infoVO member_infoVO_old = member_infoProc.read((int) session.getAttribute("member_uuid"));
    System.out.println("member_infoVO.getMember_uuid(): " + session.getAttribute("member_uuid"));

    String file1 = ""; // 원본 파일명 image
    long size1 = 0;
    String file1saved = "";
    String thumb1 = "";
    String upDir = Member_info.getUploadDir(); // C:/kd/deploy/resort_v4sbm3c/contents/storage/

    if (member_infoVO_old != null) {
      // -------------------------------------------------------------------
      // 파일 삭제 시작
      // -------------------------------------------------------------------
      file1saved = member_infoVO_old.getFile1saved(); // 실제 저장된 파일명
      thumb1 = member_infoVO_old.getThumb1(); // 실제 저장된 preview 이미지 파일명

      Tool.deleteFile(upDir, file1saved); // 실제 저장된 파일삭제
      Tool.deleteFile(upDir, thumb1); // preview 이미지 삭제
      // -------------------------------------------------------------------
      // 파일 삭제 종료
      // -------------------------------------------------------------------
    }

    // -------------------------------------------------------------------
    // 파일 전송 시작
    // -------------------------------------------------------------------

    // 전송 파일이 없어도 file1MF 객체가 생성됨.
    // <input type='file' class="form-control" name='file1MF' id='file1MF'
    // value='' placeholder="파일 선택">

    file1 = profilePhotoMF.getOriginalFilename(); // 원본 파일명
    size1 = profilePhotoMF.getSize(); // 파일 크기

    if (size1 > 0) { // 폼에서 새롭게 올리는 파일이 있는지 파일 크기로 체크 ★
      // 파일 저장 후 업로드된 파일명이 리턴됨, spring.jsp, spring_1.jpg...
      file1saved = Upload.saveFileSpring(profilePhotoMF, upDir);

      if (Tool.isImage(file1saved)) { // 이미지인지 검사
        // thumb 이미지 생성후 파일명 리턴됨, width: 250, height: 200
        thumb1 = Tool.preview(upDir, file1saved, 250, 200);
      }

    } else { // 파일이 삭제만 되고 새로 올리지 않는 경우
      file1 = "";
      file1saved = "";
      thumb1 = "";
      size1 = 0;
    }

    member_infoVO.setFile1saved(file1saved);
    member_infoVO.setThumb1(thumb1);
    member_infoVO.setSize1(size1);
    // -------------------------------------------------------------------
    // 파일 전송 코드 종료
    // -------------------------------------------------------------------

    member_infoVO.setMember_uuid((int) session.getAttribute("member_uuid"));

    // 데이터 변경 전 확인용
    System.out.println("member_infoVO: " + member_infoVO.toString());

    this.member_infoProc.update(member_infoVO); // Oracle 처리
//    ra.addAttribute ("contentsno", contentsVO.getContentsno());
//    ra.addAttribute("cateno", contentsVO.getCateno());
//    ra.addAttribute("word", word);
//    ra.addAttribute("now_page", now_page);

    return "redirect:/member/mypage";
  }


  /**
   * POST 요청시 새로고침 방지 POST 요청 처리 → redirect → url → GET → forward -> html 데이터 전송
   */
  @GetMapping(value = "/post2get")
  public String post2get(Model model, @RequestParam(name = "url", defaultValue = "") String url) {

    return url; // forward, /templates/msg.html
  }

  @GetMapping(value = "testlogin")
  public String testlogin(HttpSession session, HttpServletRequest request, HttpServletResponse response, Model model, RedirectAttributes ra) {

    String member_id = "user2";
    String member_pwd = "12345";
    String infoSave = ""; // 필요 시
    String url = ""; // 로그인 후 리다이렉트할 URL이 있다면 설정

    return login_proc(session, request, response, model, ra, member_id, member_pwd, infoSave, url);
  }

}
