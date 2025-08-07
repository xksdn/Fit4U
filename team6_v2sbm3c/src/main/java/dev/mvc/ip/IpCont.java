package dev.mvc.ip;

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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.mvc.tool.Tool;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/ip")
public class IpCont {

  @Autowired
  @Qualifier("dev.mvc.ip.IpProc")
  private IpProcInter ipProc;

  /** 블럭당 페이지 수, 하나의 블럭은 10개의 페이지로 구성됨 */
  public int page_per_block = 10;

  public IpCont() {
    System.out.println("-> IpCont created.");
  }

  @PostMapping(value = "create_member_connect")
  @ResponseBody
  public String create_member_connect_proc(HttpSession session, @RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);
    int create_flag = ipProc.create_member_connect(obj.getString("member_id"), (String)session.getAttribute("clientIp"), "이메일", "active");
//    int create_flag = ipProc.create_member_connect(obj.getString("member_id"), "121.78.128.113", "이메일", "active");

    obj.put("create_flag", create_flag);

    return obj.toString();
  }

  @GetMapping(value = "ip_list")
  public String ip_list_form(Model model) {

    return "ip/manage_ip_list";
  }

  @GetMapping(value = "ip_connect_list")
  public String ip_connect_list_form(Model model) {

    return "ip/manage_ip_connect_list";
  }
  
  @GetMapping(value = "member_connect_list")
  public String member_connect_list_form(Model model) {

    return "ip/manage_member_connect_list";
  }
  
  @GetMapping(value = "member_login_log_list")
  public String member_login_log_list_form() {
    return "ip/manage_login_log";
  }

  @PostMapping(value = "list_ajax", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String ipListAjax(@RequestBody Map<String, Object> params) {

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

    return obj.toString();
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
