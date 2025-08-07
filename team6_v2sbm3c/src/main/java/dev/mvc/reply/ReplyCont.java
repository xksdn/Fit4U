package dev.mvc.reply;

import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import dev.mvc.contents.ContentsProcInter;
import jakarta.servlet.http.HttpSession;

@RequestMapping("/reply")
@Controller
public class ReplyCont {
  public ReplyCont() {
    System.out.println("-> ReplyCont created.");  
  }
  
  @Autowired
  @Qualifier("dev.mvc.reply.ReplyProc")
  private ReplyProcInter replyProc;
  
  @Autowired
  @Qualifier("dev.mvc.contents.ContentsProc")
  private ContentsProcInter contentsProc;
  
  @ResponseBody
  @RequestMapping(value = "/create",
      method = RequestMethod.POST,
      produces = "text/plain;charset=UTF-8")
  public String create(@RequestBody ReplyVO replyVO, HttpSession session) {
  
    Integer uuid = null;
    
    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }
  
  JSONObject obj = new JSONObject();

  if (uuid == null) {
      obj.put("result", "not_logged_in");
      return obj.toString();
  }
  
  replyVO.setMember_uuid(uuid);
  int cnt = replyProc.create(replyVO);

  obj.put("cnt",cnt);
  this.contentsProc.increaseReplycnt(replyVO.getContentsno());
  return obj.toString(); // {"cnt":1}
  
  }
  
  @GetMapping(value="/list_by_contentsno_join", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String list_by_contentsno_join(@RequestParam("contentsno") int contentsno) {
    List<ReplyMemberVO> list = replyProc.list_by_contentsno_join_500(contentsno);

    JSONObject obj = new JSONObject();
    obj.put("res", list);
    System.out.println("-> obj.toString(): " + obj.toString());
    
    return obj.toString();     
  }
  
  @GetMapping(value = "/read", produces = "application/json")
  @ResponseBody
  public String read(
      @RequestParam("replyno") int replyno) {
    ReplyVO replyVO = this.replyProc.read(replyno);
    JSONObject row = new JSONObject();
    
    row.put("replyno", replyVO.getReplyno());
    row.put("contentsno", replyVO.getContentsno());
    row.put("member_uuid", replyVO.getMember_uuid());
    row.put("content", replyVO.getContent());
    row.put("rdate", replyVO.getRdate());    
    
    JSONObject obj = new JSONObject();
    obj.put("res", row);
    System.out.println(obj);
    // System.out.println("-> obj.toString(): " + obj.toString());
    return obj.toString();
  }

  /**
   * 수정 처리 
   * @param replyVO
   * @return
   */
  @PostMapping(value = "/update")
  @ResponseBody
  public String update(HttpSession session, @RequestBody ReplyVO replyVO) {
    System.out.println("-> 수정할 수신 데이터:" + replyVO.toString());
    
    Integer uuid = null;
    
    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }
    
    int cnt = 0;
    cnt = this.replyProc.update(replyVO);
    
    JSONObject json = new JSONObject();
    json.put("res", cnt);  // 1: 성공, 0: 실패

    return json.toString();
  }
  
  @PostMapping(value = "/delete")
  @ResponseBody
  public String delete(HttpSession session, 
      @RequestBody ReplyVO replyVO) {
    System.out.println("==> 수신된 JSON 객체: " + replyVO);
    Integer uuid = null;
    
    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }
    
    int cnt = 0;
    
    cnt = this.replyProc.delete(replyVO.getReplyno());
    this.contentsProc.decreaseReplycnt(replyVO.getContentsno());

    System.out.println("replyVO.getContentsno() : " + replyVO.getContentsno());
    
    JSONObject json = new JSONObject();
    json.put("res", cnt);  // 1: 성공, 0: 실패
    return json.toString();
  }
  
}