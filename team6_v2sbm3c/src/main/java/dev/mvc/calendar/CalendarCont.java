package dev.mvc.calendar;

import dev.mvc.food.FoodDetailProcInter;
import dev.mvc.food.FoodProcInter;
import dev.mvc.member_info.Member_infoProcInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/cal")
@Controller
public class CalendarCont {

  @Autowired
  private CalendarProcInter calendarProc;

  @Autowired
  private FoodProcInter foodProc;

  @Autowired
  private FoodDetailProcInter foodDetailProc;

  @Autowired
  @Qualifier("dev.mvc.member_info.Member_infoProc")
  private Member_infoProcInter member_infoProc;


  public CalendarCont () {
    System.out.println("-> CalendarCont Created.");
  }


  /**
   * POST 요청시 새로고침 방지, POST 요청 처리 완료 → redirect → url → GET → forward -> html 데이터
   * 전송
   *
   * @return
   */
  @GetMapping(value = "/post2get")
  public String post2get(Model model,
                         @RequestParam(name="url", defaultValue = "") String url) {

    return url; // forward, /templates/...
  }


  @GetMapping("/calendar")
  public String calendar() {


    return "calendar/calendar";
  }





}
