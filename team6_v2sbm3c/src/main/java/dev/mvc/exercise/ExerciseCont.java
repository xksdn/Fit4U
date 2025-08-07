package dev.mvc.exercise;

import dev.mvc.exercise.dto.ExerciseDTO;
import dev.mvc.exercise.dto.ExerciseDetailDTO;
import dev.mvc.food.FoodVO;
import dev.mvc.exercise.ExerciseProc;
import dev.mvc.exercise.ExerciseDetailProc;
import dev.mvc.member_info.Member_infoProcInter;
import dev.mvc.member_info.Member_infoVO;
import dev.mvc.tool.LLMKey;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import oracle.jdbc.proxy.annotation.Post;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.*;
import java.util.stream.IntStream;

import dev.mvc.tool.Tool;

@RequestMapping("/exercise")
@Controller
public class ExerciseCont {

  private final RestTemplate restTemplate;

  private final String openai_ip = "http://121.78.128.122:8000";
  
  @Autowired
  @Qualifier("dev.mvc.member_info.Member_infoProc")
  private Member_infoProcInter member_infoProc;
  
  @Autowired
  private ExerciseProcInter exerciseProc;
  
  @Autowired
  private ExerciseDetailProcInter exerciseDetailProc;

  public ExerciseCont(RestTemplate restTemplate) {
    System.out.println("-> ExerciseCont created.");
    this.restTemplate = restTemplate;
  }

  @GetMapping("/create")
  public String create(HttpSession session,
                       Model model,
                       HttpServletRequest request,
                       RedirectAttributes ra)
  {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    System.out.println("member_uuid : " + member_uuid);
    
    if (member_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);
    model.addAttribute("member_infoVO", member_infoVO);

    return "exercise/create";
  }

  @ResponseBody
  @PostMapping("/create")
  public Map<String, Object> create(HttpSession session, @RequestBody String json_src) {
      System.out.println("-> json_src:  " + json_src);
      JSONObject src = new JSONObject(json_src); // String -> JSON

      // FastAPI 서버 URL
      String url = openai_ip + "/routine";

      // HTTP 헤더 설정
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      Map<String, Object> userInfo = new HashMap<>();
      userInfo.put("age", Integer.parseInt(src.get("age").toString()));
      userInfo.put("gender", src.get("gender").toString());
      userInfo.put("height", Float.parseFloat(src.get("height").toString()));
      userInfo.put("weight", Float.parseFloat(src.get("weight").toString()));
      userInfo.put("goal_weight", Float.parseFloat(src.get("goal_weight").toString()));
      userInfo.put("health_conditions", src.get("health_conditions").toString());
      userInfo.put("goal", src.get("goal").toString());
      userInfo.put("activity_level", src.get("activity_level").toString());

      Map<String, Object> body = new HashMap<>();
      body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
      body.put("user_info", userInfo);
      body.put("period", Integer.parseInt(src.get("period").toString()));
      body.put("diff", src.get("diff").toString());
      body.put("can", src.get("can").toString());

      System.out.println("-> 최종 전송 JSON: " + new JSONObject(body).toString(2));

      // HttpEntity로 헤더 + 바디 묶기
      HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

      // FastAPI로 요청
      ResponseEntity<Map> responseEntity = restTemplate.exchange(
          url,
          HttpMethod.POST,
          requestEntity,
          new ParameterizedTypeReference<Map>() {}
      );

      Map<String, Object> responseBody = responseEntity.getBody();

      // 세션 저장
      session.setAttribute("goal", userInfo.get("goal"));
      session.setAttribute("activity_level", userInfo.get("activity_level"));
      session.setAttribute("height", userInfo.get("height"));
      session.setAttribute("weight", userInfo.get("weight"));
      session.setAttribute("goal_weight", userInfo.get("goal_weight"));
      session.setAttribute("age", userInfo.get("age"));
      session.setAttribute("gender", userInfo.get("gender"));
      session.setAttribute("diff", body.get("diff"));
      session.setAttribute("period", body.get("period"));
      session.setAttribute("can", body.get("can"));
      session.setAttribute("tdee", responseBody.get("tdee"));

      System.out.println("세션 ID at /create: " + session.getId());

      // ✅ Map을 그대로 반환하면 Spring이 UTF-8 JSON으로 자동 직렬화
      return responseBody;
  }
  
  @GetMapping("/result")
  public String result(HttpSession session, 
      HttpServletRequest request,
      Model model, RedirectAttributes ra) {
    System.out.println("세션 ID at /result: " + session.getId());
    
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");
    Integer staff_uuid = (Integer) session.getAttribute("staff_uuid");
    
    System.out.println("staff_uuid : " + staff_uuid);
    System.out.println("member_uuid : " + member_uuid);
    
    if (member_uuid == null && staff_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);
    model.addAttribute("member_infoVO", member_infoVO);
    model.addAttribute("goal", session.getAttribute("goal"));
    model.addAttribute("activity_level", session.getAttribute("activity_level"));

    return "exercise/result";
  }
  
  @Transactional
  @ResponseBody
  @PostMapping(value = "/result", produces = "application/json; charset=UTF-8")
  public String result_proc(HttpSession session, Model model, 
      @RequestBody ExerciseDTO dto) {
    
    System.out.println("세션 ID at POST /result: " + session.getId());
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      return "redirect:/member/login";
    }
    
    String goal = (String) session.getAttribute("goal");
    Float tdee = ((Number) session.getAttribute("tdee")).floatValue();
    Float goal_weight = (Float) session.getAttribute("goal_weight");
    Integer period = (Integer) session.getAttribute("period");
    String diff = (String) session.getAttribute("diff");
    String activity_level = (String) session.getAttribute("activity_level");
    String can = (String) session.getAttribute("can");
    Float avgKcal = dto.getAvg_kcal();    // 이미 계산되어 있음
       
    ExerciseVO exerciseVO = new ExerciseVO();
    exerciseVO.setMember_uuid(member_uuid);
    exerciseVO.setRoutine_name(dto.getRoutine_name());
    exerciseVO.setGoal(goal);
    exerciseVO.setGoal_weight(goal_weight);
    exerciseVO.setTdee(tdee);
    exerciseVO.setPeriod(period);
    exerciseVO.setActivity_level(activity_level);
    exerciseVO.setCan(can);
    exerciseVO.setAvg_kcal(avgKcal);
    exerciseVO.setDiff(diff);

    int cnt = this.exerciseProc.create(exerciseVO);

    int savedRoutineId = exerciseVO.getRoutine_id();
    List<ExerciseDetailDTO> exList = dto.getExercises();
    
    for (ExerciseDetailDTO d : exList) {
      ExerciseDetailVO detailVO = new ExerciseDetailVO();
      detailVO.setRoutine_id(savedRoutineId);
      detailVO.setExercise_name(d.getExercise_name());
      detailVO.setSet_cnt(d.getSet_cnt());
      detailVO.setCnt(d.getCnt());
      detailVO.setUnit(d.getUnit());
      detailVO.setKcal(d.getKcal());
      detailVO.setEx_days(d.getEx_days());
      // detailVO.setEx_youtube(d.getEx_youtube()); // optional

      int detail_cnt = this.exerciseDetailProc.create(detailVO);
    }
// if cnt and detail cnt == 1
    JSONObject obj = new JSONObject();
    obj.put("success", true);
    obj.put("message", "운동 루틴 저장 성공");
    return obj.toString();
  }



  @GetMapping("/list")
  public String list(@RequestParam(value = "keyword", required = false) String keyword,
                     @RequestParam(value = "now_page", required = false, defaultValue = "1") int now_page,
                     @RequestParam(value = "sort", required = false, defaultValue = "new") String sort,
                     HttpSession session, 
                     HttpServletRequest request,
                     Model model,
                     RedirectAttributes ra) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");
    Integer staff_uuid = (Integer) session.getAttribute("staff_uuid");
    
    System.out.println("staff_uuid : " + staff_uuid);
    System.out.println("member_uuid : " + member_uuid);
    
    if (member_uuid == null && staff_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    int size = 10;
    int startRow = (now_page - 1) * size +1;
    int endRow = now_page * size;

    Map<String, Object> param = new HashMap<>();
    param.put("member_uuid", member_uuid);
    param.put("keyword", keyword);
    param.put("startRow", startRow);
    param.put("endRow", endRow);
    param.put("sort", sort);

    ArrayList<ExerciseVO> exerciseList = this.exerciseProc.searchPaging(param);
    int totalCount = exerciseProc.count(param);
    int totalPages = (int) Math.ceil(totalCount / (double) size);
    if (totalPages == 0) totalPages = 1;


    model.addAttribute("exerciseList", exerciseList);
    model.addAttribute("keyword", keyword);
    model.addAttribute("now_page", now_page);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("totalCount", totalCount);
    model.addAttribute("sort", sort);

//    ArrayList<FoodVO> foodList = this.foodProc.list_all(member_uuid);
//    model.addAttribute("foodList", foodList);
    return "exercise/list";
  }
  
  @GetMapping("/detail/{routine_id}")
  public String read(@PathVariable("routine_id") int routine_id,  
      HttpSession session,
      HttpServletRequest request,
      Model model, RedirectAttributes ra) {
    
      Integer member_uuid = (Integer) session.getAttribute("member_uuid");
      Integer staff_uuid = (Integer) session.getAttribute("staff_uuid");
      
      System.out.println("staff_uuid : " + staff_uuid);
      System.out.println("member_uuid : " + member_uuid);
      
      if (member_uuid == null && staff_uuid == null) {
        String url = request.getRequestURI();
          ra.addFlashAttribute("code", "no_permission");
        return "redirect:/member/login_msg?url="+url;
      }

      // 1. 루틴 기본 정보 가져오기
      ExerciseVO exerciseVO = this.exerciseProc.read(member_uuid, routine_id);
      Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);

      // 2. 일자별 운동 상세 데이터 가져오기 (1~7일)
      ArrayList<ExerciseDetailVO> detailVOS = this.exerciseDetailProc.list_by_routine_id(routine_id);

      // 3. 요일 이름 한글 매핑
      List<String> daysKor = Arrays.asList("월요일", "화요일", "수요일", "목요일", "금요일", "토요일", "일요일");

      // 4. 요일별 운동 리스트 및 칼로리 맵
      Map<Integer, List<ExerciseDetailVO>> routineMap = new HashMap<>();
      Map<Integer, Integer> dailyKcalMap = new HashMap<>();

      for (int day = 1; day <= 7; day++) {
          final int today = day;
          List<ExerciseDetailVO> list = detailVOS.stream()
                  .filter(vo -> vo.getEx_days() == today)
                  .toList();
          routineMap.put(day, list);

          int kcalSum = list.stream().mapToInt(ExerciseDetailVO::getKcal).sum();
          dailyKcalMap.put(day, kcalSum);
      }

      // 5. 주간 통계 계산
      int weeklyTotal = detailVOS.stream().mapToInt(ExerciseDetailVO::getKcal).sum();
      double weeklyAvg = Math.round((weeklyTotal / 7.0) * 10) / 10.0;
      int routineCount = detailVOS.size();

      model.addAttribute("exerciseVO", exerciseVO);
      model.addAttribute("member_infoVO", member_infoVO);
      model.addAttribute("routineMap", routineMap);
      model.addAttribute("dailyKcalMap", dailyKcalMap);
      model.addAttribute("daysKor", daysKor);
      model.addAttribute("weeklyTotal", weeklyTotal);
      model.addAttribute("weeklyAvg", weeklyAvg);
      model.addAttribute("routineCount", routineCount);

      return "exercise/detail";
  }
  
  @PostMapping("/delete/{routine_id}")
  @ResponseBody
  public String deleteRoutine(@PathVariable("routine_id") int routine_id, 
      HttpSession session,
      HttpServletRequest request,
      Model model, RedirectAttributes ra) {
    
      Integer member_uuid = (Integer) session.getAttribute("member_uuid");
      Integer staff_uuid = (Integer) session.getAttribute("staff_uuid");
      
      System.out.println("staff_uuid : " + staff_uuid);
      System.out.println("member_uuid : " + member_uuid);
      
      if (member_uuid == null && staff_uuid == null) {
        String url = request.getRequestURI();
        ra.addFlashAttribute("code", "no_permission");
        return "redirect:/member/login_msg?url="+url;
      }
      // 1. 상세 운동 삭제
      exerciseDetailProc.delete(routine_id);

      // 2. 루틴 삭제
      int deleted = exerciseProc.delete(routine_id);
      return deleted > 0 ? "success" : "fail";
  }
  
  @PostMapping("/updateName")
  @ResponseBody
  public String updateName(@RequestBody ExerciseVO exerciseVO, HttpSession session) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");


    exerciseVO.setMember_uuid(member_uuid);
    exerciseProc.updateRoutineName(exerciseVO);

    return "성공";
  }

}
