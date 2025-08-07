package dev.mvc.member;

import dev.mvc.staff.StaffProcInter;
import dev.mvc.staff.StaffVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/member")
public class MemberRestCont {

  @Autowired
  @Qualifier("dev.mvc.member.MemberProc") // @Service("dev.mvc.member.MemberProc")
  private MemberProcInter memberProc;

  @Autowired
  @Qualifier("dev.mvc.staff.StaffProc")
  private StaffProcInter staffProc;

  @PostMapping("/member_signup")
  public ResponseEntity<?> member_signup(@RequestBody MemberVO memberVO) {
    int result = this.memberProc.create(memberVO);

    if (result == 1) {
      return ResponseEntity.ok().body(Map.of("sw", true));
    } else {
      return ResponseEntity.status(400).body(Map.of("sw", false));
    }
  }


  // 로그인
  @PostMapping("/member_login")
  public ResponseEntity<?> member_login(@RequestBody Map<String, String> param, HttpSession session) {
    String member_id = param.get("member_id");
    String member_pwd = param.get("member_pwd");
    HashMap<String, Object> map = new HashMap<>();
    map.put("member_id", member_id);
    map.put("member_pwd", member_pwd);

    int result = this.memberProc.login(map);
    MemberVO memberVO = this.memberProc.readMemberVOByID(member_id);


    if (result == 1) {
      session.setAttribute("member_uuid", memberVO.getMember_uuid());
      session.setAttribute("member_id", member_id);
      session.setAttribute("nickname", memberVO.getNickname());
      return ResponseEntity.ok().body(Map.of("sw", true, "nickname", memberVO.getNickname(), "member_uuid", memberVO.getMember_uuid()));
    } else {
      return ResponseEntity.status(401).body(Map.of("sw", false));
    }
  }

  @PostMapping("/member_logout")
  public ResponseEntity<?> member_logout(HttpSession session) {

    session.invalidate();

    return ResponseEntity.ok().body(Map.of("logout",true));

  }




  @PostMapping("/staff_signup")
  public ResponseEntity<?> staff_signup(@RequestBody StaffVO staffVO) {
    int result = this.staffProc.create(staffVO);

    if (result == 1) {
      return ResponseEntity.ok().body(Map.of("sw", true));
    } else {
      return ResponseEntity.status(400).body(Map.of("sw", false));
    }
  }


  // 로그인
  @PostMapping("/staff_login")
  public ResponseEntity<?> staff_login(@RequestBody Map<String, String> param, HttpSession session) {
    String staff_id = param.get("staff_id");
    String staff_pwd = param.get("staff_pwd");
    HashMap<String, Object> map = new HashMap<>();
    map.put("staff_id", staff_id);
    map.put("staff_pwd", staff_pwd);

    int result = this.staffProc.login(map);
//    MemberVO memberVO = this.memberProc.readMemberVOByID(member_id);


    if (result == 1) {
//      session.setAttribute("member_uuid", memberVO.getMember_uuid());
//      session.setAttribute("member_id", member_id);
//      session.setAttribute("nickname", memberVO.getNickname());
      int staff_uuid = this.staffProc.selectStaffUUIDFromStaffID(staff_id);
      System.out.println("staff_uuid: "+staff_uuid);
      
      return ResponseEntity.ok().body(Map.of("sw", true, "staff_uuid", staff_uuid));
    } else {
      return ResponseEntity.status(401).body(Map.of("sw", false));
    }
  }

  @PostMapping("/staff_logout")
  public ResponseEntity<?> staff_logout(HttpSession session) {

    session.invalidate();

    return ResponseEntity.ok().body(Map.of("logout",true));

  }


}
