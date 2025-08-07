package dev.mvc.staff;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.mvc.ip.IpProcInter;
import dev.mvc.log.LogProcInter;
import dev.mvc.member.MemberProcInter;
import dev.mvc.member_contact.MemberContactProcInter;
import dev.mvc.tool.EmailCerification;
import dev.mvc.tool.LLMKey;
import dev.mvc.tool.MMSTool;
import dev.mvc.tool.MailTool;
import dev.mvc.tool.SMSTool;
import dev.mvc.tool.Tool;
import dev.mvc.tool.Upload;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping(value = "/staff")
public class StaffCont {

  private SMSTool smsTool;
  private MMSTool mmsTool;
  private MailTool mailTool;
  private EmailCerification emailCerification;
  private final String mms_storage_filePath = "C:\\kd\\deploy\\mms\\storage\\";
  private final String mms_generated_filePath = "C:\\kd\\deploy\\mms\\generated_image\\";
  
  private final String team_address = "121.78.128.122";
  private final String local_address = "localhost";

  @Autowired
  @Qualifier("dev.mvc.staff.StaffProc")
  private StaffProcInter staffProc;

  @Autowired
  @Qualifier("dev.mvc.log.LogProc")
  private LogProcInter logproc;

  @Autowired
  @Qualifier("dev.mvc.ip.IpProc")
  private IpProcInter ipProc;

  @Autowired
  @Qualifier("dev.mvc.member.MemberProc")
  private MemberProcInter memberProc;

  @Autowired
  @Qualifier("dev.mvc.member_contact.MemberContactProc")
  private MemberContactProcInter MemberContactProc;

  private final RestTemplate restTemplate;

  public int page_per_block = 10;

  public StaffCont(SMSTool smsTool, MMSTool mmsTool, MailTool mailTool, EmailCerification emailCerification,
      RestTemplate restTemplate) {
    this.smsTool = smsTool;
    this.mmsTool = mmsTool;
    this.mailTool = mailTool;
    this.emailCerification = emailCerification;
    this.restTemplate = restTemplate;
  }

  @GetMapping(value = "findId")
  public String findid() {
    return "staff/staff_findid";
  }

  @PostMapping(value = "manager_check")
  @ResponseBody
  public String manager_check_proc(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    String manager_name = obj.getString("manager_name");
    String manager_phone = obj.getString("manager_phone");

    System.out.println("manager_name : " + manager_name);
    System.out.println("manager_phone : " + manager_phone);

    int identity_check_flag = this.staffProc.manager_exist_from_NameAndPhonenum(manager_name, manager_phone);

    System.out.println("identity_check_flag : " + identity_check_flag);

    JSONObject response = new JSONObject();
    response.put("identity_check_flag", identity_check_flag);

    return response.toString();

  }

  @PostMapping(value = "send_phone_auth")
  @ResponseBody
  public String phone_auth_proc(HttpSession session, @RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    String manager_phone = obj.getString("manager_phone");
    String auth_code = Tool.generateAuthCode();

    System.out.println("manager_phone : " + manager_phone);
    System.out.println("auth_code : " + auth_code);

    int send_flag = 0;
    try {
      smsTool.sendSMSMessage(manager_phone, auth_code);
      session.setAttribute("auth_code", auth_code);
      send_flag = 1;
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    JSONObject response = new JSONObject();
    response.put("send_flag", send_flag);

    return response.toString();

  }

  @PostMapping(value = "verify_auth_code")
  @ResponseBody
  public String verify_auth_code(HttpSession session, @RequestBody String json_src) {
    System.out.println("verify_auth_code called");

    JSONObject obj = new JSONObject(json_src);

    String input_code = obj.getString("auth_code");
    String session_code = (String) session.getAttribute("auth_code");

    // 보안 코드 일치 시 result = 1, 일치하지 않을 시 result = 0
    int verify_flag;

    if (input_code == session_code || input_code.equals(session_code) || session_code.equals(input_code)) {
      verify_flag = 1;
      removeAuthCode(session);
    } else {
      verify_flag = 0;
    }

    obj.put("verify_flag", verify_flag);

    System.out.println("verify_flag : " + verify_flag);

    return obj.toString();
  }

  @PostMapping(value = "send_email_auth")
  @ResponseBody
  public String email_auth_proc(HttpSession session, @RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    String member_email = (String) obj.get("manager_email");

    int send_flag;

    try {
      String auth_code = emailCerification.send_CerificationEmail_to_member(member_email);
      session.setAttribute("auth_code", auth_code);
      send_flag = 1;
    }

    catch (Exception e) {
      send_flag = 0;
    }

    obj.put("send_flag", send_flag);

    return obj.toString();

  }

  @PostMapping(value = "/login")
  public String login_proc(HttpSession session, HttpServletRequest request, HttpServletResponse response, Model model,
      @RequestParam(value = "member_id", defaultValue = "") String member_id,
      @RequestParam(value = "member_pwd", defaultValue = "") String member_pwd,
      @RequestParam(value = "infoSave", defaultValue = "") String infoSave,
      @RequestParam(value = "url", defaultValue = "") String url) {

    String clientIp = getClientIp(request);
    request.getSession().setAttribute("clientIp", clientIp);

    String staff_id = member_id;
    String staff_pwd = member_pwd;

    HashMap<String, Object> map = new HashMap<String, Object>();
    map.put("staff_id", staff_id);
    map.put("staff_pwd", staff_pwd);

    int login_success_flag = this.staffProc.login(map);

    if (login_success_flag == 1) {

      Integer staff_uuid = this.staffProc.selectStaffUUIDFromStaffID(staff_id);
      if (staff_uuid == null) {
        model.addAttribute("code", "login_fail");
        return "msg";
      }

      int staff_login_log_id = this.logproc.StaffLoggedIn(staff_id, clientIp);

      StaffVO staffVO = this.staffProc.read(staff_uuid);

      session.setAttribute("staff_uuid", staffVO.getStaff_uuid());
      session.setAttribute("staff_id", staffVO.getStaff_id());
      session.setAttribute("staff_level", staffVO.getStaff_level());

      session.setAttribute("login_log_id", staff_login_log_id);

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

    session.invalidate(); // 모든 세션 변수 삭제
    return "redirect:/";
  }

  public void removeAuthCode(HttpSession session) {
    session.setAttribute("auth_code", "");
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

    if (ip.startsWith("192.") || ip.startsWith("127.")) {
      return "LOCALHOST";
    }

    return ip;
  }

  @GetMapping(value = "testlogin")
  public String testlogin(HttpSession session, HttpServletRequest request, HttpServletResponse response, Model model) {

    String member_id = "admin";
    String member_pwd = "1234";
    String infoSave = ""; // 필요 시
    String url = ""; // 로그인 후 리다이렉트할 URL이 있다면 설정

    return login_proc(session, request, response, model, member_id, member_pwd, infoSave, url);
  }

  @GetMapping(value = "manage_contact")
  public String manage_contact_form() {
    return "staff/manage_contact";
  }

  // @todo 현재 코드는 전체 회원을 대상으로만 작성 되어 있음
  // 추후 특정회원(전체회원도 포함)이 가능한 코드로 수정이 필요함
  @PostMapping(value = "send_mms")
  public String send_mms_proc(HttpSession session, Model model, 
      @RequestParam("title") String title,
      @RequestParam("content") String content,
      @RequestParam(value = "mms_image", required = false) MultipartFile mms_image,
      @RequestParam(value = "generatedFilename", required = false) String generatedFilename,
      @RequestParam(value = "textPrompt", required = false) String textPrompt,
      @RequestParam(value = "imagePrompt", required = false) String imagePrompt) {

    System.out.println("=== send_mms 시작 ===");

    String filename = "";
    String filepath = "";

    try {
      // 1. 업로드된 파일이 있는 경우
      if (mms_image != null && !mms_image.isEmpty()) {
        System.out.println("[1] 업로드된 파일 처리 시작");
        String file1 = mms_image.getOriginalFilename();
        long size1 = mms_image.getSize();
        System.out.println("[1-1] 업로드된 파일명: " + file1);
        System.out.println("[1-2] 파일 크기: " + size1);

        if (size1 > 0 && Tool.checkUploadFile(file1)) {
          System.out.println("[1-3] 파일 유효성 검증 통과");

          String file1saved = Upload.saveFileSpring(mms_image, this.mms_storage_filePath);
          System.out.println("[1-4] 저장된 파일명: " + file1saved);

          if (Tool.isImage(file1saved)) {
            System.out.println("[1-5] 이미지 파일 확인 완료");

            filename = file1saved;
            filepath = this.mms_storage_filePath + file1saved;
          } else {
            System.out.println("[1-6] 저장된 파일이 이미지가 아님");
          }
        } else {
          System.out.println("[1-7] 파일 유효성 검사 실패");
        }
      }

      // 2. AI 생성 파일이 있는 경우 - storage 폴더로 복사
      else if (generatedFilename != null && !generatedFilename.isEmpty()) {
        System.out.println("[2] AI 생성 파일 복사 시작");

        String sourceFilePath = this.mms_generated_filePath + generatedFilename;
        String targetFilePath = this.mms_storage_filePath + generatedFilename;

        try {
          Files.copy(Paths.get(sourceFilePath), Paths.get(targetFilePath), StandardCopyOption.REPLACE_EXISTING);
          filename = generatedFilename;
          filepath = targetFilePath;

        } catch (IOException e) {
          System.out.println("[2-2] 파일 복사 오류 발생");
          model.addAttribute("reason", e);
          model.addAttribute("code", Tool.STAFF_SEND_FAILED);
          return "msg";
        }
      }

      // 파일명이 없을 시 리턴
      if (filename == null || filename.isEmpty()) {
        System.out.println("[3] 파일명이 비어 있음 - 실패 처리");
        model.addAttribute("reason", "파일명이 없음");
        model.addAttribute("code", Tool.STAFF_SEND_FAILED);
        return "msg";
      }

      System.out.println("[4] 광고 수신 동의 회원 목록 조회 시작");
      ArrayList<Integer> member_uuidIDList = this.memberProc.selectMemberUUIDIsAdAgreeY();
      System.out.println("[4-1] 대상 회원 수: " + member_uuidIDList.size());

      // params Map 생성
      System.out.println("[5] params 생성 및 contact_details 저장 시작");
      Map<String, Object> params = new HashMap<>();
      params.put("title", title);
      params.put("content", content);
      params.put("filename", filename);
      params.put("filepath", filepath);
      params.put("text_prompt", textPrompt);
      params.put("image_prompt", imagePrompt);

      int inserted_contactDetailsID = this.MemberContactProc.insertContactDetailsFromMap(params);
      System.out.println("[5-1] 저장된 contact_details_id: " + inserted_contactDetailsID);

      System.out.println("[6] MMS 전송 시작");
      mmsTool.sendFileToMultipleMember(member_uuidIDList, (int) session.getAttribute("staff_uuid"),
          inserted_contactDetailsID);
      System.out.println("[6-1] MMS 전송 완료");

      model.addAttribute("code", Tool.STAFF_SEND_SUCCESS);
      System.out.println("[7] 완료: 성공 반환");
      return "msg";

    } catch (Exception e) {
      System.out.println("[ERROR] MMS 전송 중 예외 발생: " + e.getMessage());
      e.printStackTrace();
      model.addAttribute("reason", e.getMessage());
      model.addAttribute("code", Tool.STAFF_SEND_FAILED);
      return "msg";
    }
  }

  @PostMapping(value = "generateImageFromPrompt")
  @ResponseBody
  public String generateImageFromPrompt_proc(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);
    JSONObject response = new JSONObject();

    if (obj.get("prompt") == null || obj.get("prompt") == "") {
      response.put("filename", 0);
      return response.toString();
    }

    String prompt = obj.getString("prompt");
    String url = "http://" + this.team_address + ":8000/member_img";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // 요청 바디에 담을 데이터
    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("prompt", prompt);

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    String filename = restTemplate.postForObject(url, requestEntity, String.class);
    filename = filename.replaceAll("^\"|\"$", ""); // 쌍따음표 생기는 것을 방지

    String filepath = this.mms_generated_filePath + filename;

    response.put("filename", filename);
    response.put("filepath", filepath);

    System.out.println("response : " + response);

    return response.toString();
  }

  @PostMapping(value = "generateTitleAndContentFromPrompt", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String generateTitleAndContentFromPrompt_proc(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);
    JSONObject response = new JSONObject();

    if (obj.get("prompt") == null || obj.get("prompt") == "") {
      response.put("success_flag", 0);
      return response.toString();
    }

    String prompt = obj.getString("prompt");
    String url = "http://" + this.team_address + ":8000/generateTitleAndContentFromPrompt";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("prompt", prompt);

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    try {
      String result = restTemplate.postForObject(url, requestEntity, String.class);

      // FastAPI 응답이 JSON이므로 바로 JSONObject로 파싱
      JSONObject resultJson = new JSONObject(result);
      response.put("success_flag", 1);
      response.put("title", resultJson.optString("title"));
      response.put("content", resultJson.optString("content"));

    } catch (Exception e) {
      response.put("success_flag", 0);
      response.put("error", "FastAPI 호출 중 오류 발생: " + e.getMessage());
    }

    return response.toString();

  }

  @PostMapping(value = "send_email")
  public String send_email_proc(HttpSession session, Model model,
      @RequestParam(value = "title", required = true) String title,
      @RequestParam(value = "content", required = true) String content,
      @RequestParam(value = "textPrompt", required = false) String textPrompt) {
    
    JSONObject response = new JSONObject();
    
    int staff_uuid = (int)session.getAttribute("staff_uuid");

    HashMap<String, Object> map = new HashMap<>();
    map.put("title", title);
    map.put("content", content);
    map.put("text_prompt", textPrompt);
    
    int inserted_contactDetailsID = this.MemberContactProc.insertContactDetailsFromMap(map);

    ArrayList<Integer> member_uuidList = this.memberProc.selectMemberUUIDIsAdAgreeY();

    try { // @todo : 쓰레드를 사용하는 코드로 발전 가능 있음 시간 여유 있다면 수정해보자
      mailTool.send_email_multiple_member(member_uuidList, staff_uuid, inserted_contactDetailsID);
      model.addAttribute("code", Tool.STAFF_SEND_SUCCESS);
    } catch (Exception e) {
      model.addAttribute("code", Tool.STAFF_SEND_FAILED);
      model.addAttribute("reason", e.getMessage());
    }

    return "msg";
  }
  
  @PostMapping(value="translateTitleAndContentFromEmail", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String translateTitleAndContentFromEmail_proc(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);
    String url = "http://" + this.team_address + ":8000/translateTitleAndContentFromEmail";
    
    String title = obj.getString("title");
    String content = obj.getString("content");
    String language = obj.getString("language");
    
    System.out.println("language : " + language);
    
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("title", title);
    body.put("content", content);
    body.put("language", language);

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);
    
    Map<String, Object> translatedTitleAndContent = restTemplate.postForObject(url, requestEntity, Map.class);
    
    System.out.println("translatedTitleAndContent : " + translatedTitleAndContent);
    
    JSONObject response = new JSONObject();
    response.put("translatedTitleAndContent", translatedTitleAndContent);
    
    return response.toString();
    
  }

  @GetMapping(value = "manage_dashboard")
  public String dashboard_form(HttpSession session, Model model) {

    StaffVO staffVO = this.staffProc.read((int) session.getAttribute("staff_uuid"));
    StaffDashBoardDTO staffDashBoardDTO = new StaffDashBoardDTO();
    staffDashBoardDTO.setTotalIpCount(this.ipProc.countAllJoinIPRecord());
    staffDashBoardDTO.setBlockedIpCount(this.ipProc.countALLBlockedIPRecord());
    staffDashBoardDTO.setActiveIpConnections(this.ipProc.countALLSuccessIpConnectLog());
    staffDashBoardDTO.setAbnormalIpConnections(this.ipProc.countALLFailedIpConnectLog());
    staffDashBoardDTO.setConnectedMembers(this.ipProc.countALLMemberConnect());
    staffDashBoardDTO.setDeniedMembers(this.ipProc.countALLStatusIsNFromMemberConnect());
    staffDashBoardDTO.setAllLoginCount(this.logproc.countALLMemberLoginlog());
    staffDashBoardDTO.setTodayLoginCount(this.logproc.countALLTodayMemberLoginlog());
    staffDashBoardDTO.setTotalMemberCount(this.memberProc.countTotalMemberCount());
    staffDashBoardDTO.setMonthMemberCount(this.memberProc.countMonthMemberCount());
    staffDashBoardDTO.setTodayStaffSendCount(this.MemberContactProc.countTodayStaffSendRecord());
    staffDashBoardDTO.setTotalStaffSendCount(this.MemberContactProc.countTotalStaffSendRecord());

    model.addAttribute(staffVO);
    model.addAttribute(staffDashBoardDTO);

    return "staff/manage_dashboard";
  }

  @GetMapping(value = "manage_member_list")
  public String manage_member_list() {
    return "staff/manage_member_list";
  }
  
  @GetMapping(value = "manage_staff_send_list")
  public String manage_staff_send_list() {
    return "staff/manage_staff_send_list";
  }

  @PostMapping(value = "list_ajax", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String ListAjax(@RequestBody Map<String, Object> params) {

    System.out.println("passed");
    System.out.println("params : " + params);

    List<Map<String, Object>> list = this.ipProc.search_paging(params, (int) params.get("now_page"),
        (int) params.get("record_per_page"), (int) params.get("list_type"));

    System.out.println("list : " + list);

    int search_count = this.ipProc.count_list_RECORD(params, (int) params.get("list_type"));
    String paging = this.ipProc.pagingBox((int) params.get("now_page"), params, search_count,
        (int) params.get("record_per_page"), this.page_per_block);

    JSONObject obj = new JSONObject();
    obj.put("list", list);
    obj.put("search_count", search_count);
    obj.put("paging", paging);

    System.out.println("list : " + list);
    System.out.println("search_count : " + search_count);
    System.out.println("paging : " + paging);

    return obj.toString();
  }
  
  @PostMapping(value ="list_ajax_detail", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public Object ListDetailAjax(@RequestBody Map<String, Object> params) {
    
    System.out.println("list_ajax_detail - params : " + params);
    
    Object selectedVO = this.ipProc.getVOFromIdAndType(params);
    
    System.out.println("selectedVO : " + selectedVO);
    
    return selectedVO;
  }

  @PostMapping("update_detail")
  @ResponseBody
  public Object update_detail(@RequestBody Map<String, Object> params) {

    System.out.println("params update_detail : " + params);

    Object updatedVO = null;

    updatedVO = ipProc.update_VO_dynamic(params);

    System.out.println("updatedVO : " + updatedVO);

    return updatedVO;
  }

}
