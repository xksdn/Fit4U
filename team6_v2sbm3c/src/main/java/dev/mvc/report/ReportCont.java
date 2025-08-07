package dev.mvc.report;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.mvc.exercise.ExerciseDetailProcInter;
import dev.mvc.exercise.ExerciseDetailVO;
import dev.mvc.exercise.ExerciseProcInter;
import dev.mvc.exercise.ExerciseVO;
import dev.mvc.food.FoodDetailProcInter;
import dev.mvc.food.FoodDetailVO;
import dev.mvc.food.FoodProcInter;
import dev.mvc.food.FoodVO;
import dev.mvc.member_info.Member_infoProcInter;
import dev.mvc.member_info.Member_infoVO;
import dev.mvc.record.exercise.ExRecordDetailProcInter;
import dev.mvc.record.exercise.ExRecordDetailVO;
import dev.mvc.record.exercise.ExRecordProcInter;
import dev.mvc.record.exercise.ExRecordVO;
import dev.mvc.record.food.FoodrecordDetailProcInter;
import dev.mvc.record.food.FoodrecordDetailVO;
import dev.mvc.record.food.FoodrecordProcInter;
import dev.mvc.record.food.FoodrecordVO;
import dev.mvc.tool.LLMKey;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@RequestMapping("/report")
@Controller
public class ReportCont {

  @Autowired
  private ReportProcInter reportProc;

  @Autowired
  private FoodrecordProcInter foodrecordProc;

  @Autowired
  private FoodrecordDetailProcInter foodrecordDetailProc;

  @Autowired
  private ExRecordProcInter exRecordProc;

  @Autowired
  private ExRecordDetailProcInter exRecordDetailProc;

  @Autowired
  private FoodProcInter foodProc;

  @Autowired
  private FoodDetailProcInter foodDetailProc;

  @Autowired
  private ExerciseProcInter exerciseProc;

  @Autowired
  private ExerciseDetailProcInter exerciseDetailProc;

  @Autowired
  @Qualifier("dev.mvc.member_info.Member_infoProc")
  private Member_infoProcInter member_infoProc;

  private final RestTemplate restTemplate;

  private final String openai_ip = "http://121.78.128.122:8000";


  public ReportCont(RestTemplate restTemplate) {
    System.out.println("-> Created ReportCont");
    this.restTemplate = restTemplate;
  }


  @GetMapping("/create")
  public String create(HttpSession session, Model model, HttpServletRequest request) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();

      return "redirect:/member/login_msg?url="+url;
    }

    ArrayList<FoodVO> foodList = this.foodProc.list_all(member_uuid);
    ArrayList<ExerciseVO> exList = this.exerciseProc.list_all(member_uuid);

    model.addAttribute("foodList", foodList);
    model.addAttribute("exList", exList);


    return "report/create";
  }


  @ResponseBody
  @PostMapping(value = "create", produces = "application/json; charset=UTF-8")
  public String create_proc(HttpSession session, @RequestBody String json_src) {

    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    System.out.println("-> json_src:  " + json_src);
    JSONObject src = new JSONObject(json_src); // String -> JSON

    // 넘겨받은 json_src에서 food_id, routine_id를 추출
    Integer food_id = Integer.parseInt(src.getString("food_id"));
    Integer routine_id = Integer.parseInt(src.getString("routine_id"));
    String period_start = src.getString("period_start");

    // 시작일을 기준으로 일주일 후 날짜 계산
    LocalDate start = LocalDate.parse(period_start);
    LocalDate end = start.plusDays(6);
    String period_end = end.toString();

    // Member_info에서 몸무게 추출
    Member_infoVO memberInfoVO = this.member_infoProc.read(member_uuid);
    Integer weight = memberInfoVO.getWeight();


    // "diet_recommend": [ 선택한 일주일 치 식단 내용 ]
    ArrayList<FoodDetailVO> detailList = this.foodDetailProc.list_all_week(food_id);
    ArrayList<Map<String, Object>> diet_recommend = new ArrayList<>();

    for (int i = 0; i < 7; i++) {
      LocalDate curDate = start.plusDays(i);

      int fday = i + 1;

      FoodDetailVO breakfast = null;
      FoodDetailVO lunch = null;
      FoodDetailVO dinner = null;
      for (FoodDetailVO vo : detailList) {
        if (vo.getFday() == fday) {
          if ("breakfast".equals(vo.getFood_type())) breakfast = vo;
          else if ("lunch".equals(vo.getFood_type())) lunch = vo;
          else if ("dinner".equals(vo.getFood_type())) dinner = vo;
        }
      }

      Map<String, Object> dayMap = new LinkedHashMap<>();
      dayMap.put("date", curDate.toString());

      dayMap.put("breakfast", breakfast != null ? Map.of(
              "food_list", breakfast.getFood_list(),
              "meal_calorie", breakfast.getMeal_calorie(),
              "meal_carb", breakfast.getMeal_carb(),
              "meal_protein", breakfast.getMeal_protein(),
              "meal_fat", breakfast.getMeal_fat()
      ): null);
      dayMap.put("lunch", lunch != null ? Map.of(
              "food_list", lunch.getFood_list(),
              "meal_calorie", lunch.getMeal_calorie(),
              "meal_carb", lunch.getMeal_carb(),
              "meal_protein", lunch.getMeal_protein(),
              "meal_fat", lunch.getMeal_fat()
      ): null);
      dayMap.put("dinner", dinner != null ? Map.of(
              "food_list", dinner.getFood_list(),
              "meal_calorie", dinner.getMeal_calorie(),
              "meal_carb", dinner.getMeal_carb(),
              "meal_protein", dinner.getMeal_protein(),
              "meal_fat", dinner.getMeal_fat()
      ): null);

      diet_recommend.add(dayMap);
    }
    // ---------------------------------------------------------------------------------------------
    // "diet_actual": [ 설정한 기간에 있는 식사 기록 ]
    ArrayList<Map<String, Object>> diet_actual = new ArrayList<>();

    for (int i = 0; i < 7; i++) {
      LocalDate curDate = start.plusDays(i);
      DateTimeFormatter dbFormatter = DateTimeFormatter.ofPattern("yy/MM/dd");
      String dateStr = curDate.format(dbFormatter);

      Map<String, Object> dayMap = new LinkedHashMap<>();

      dayMap.put("date", dateStr);

      String[] meals = {"breakfast", "lunch", "dinner"};
      for (String meal : meals) {
//        System.out.println("-> diet_actual 파라미터: member_uuid=" + member_uuid + ", dateStr=" + dateStr + ", meal=" + meal);
        Map<String, Object> param = new HashMap<>();
        param.put("member_uuid", member_uuid);
        param.put("frecord_date", dateStr);
        param.put("meal_type", meal);
        FoodrecordVO foodrecordVO = this.foodrecordProc.findByMemberAndDateAndMeal(param);
//        System.out.println("-> foodrecordVO: " + foodrecordVO);

        if (foodrecordVO != null) {
          int frecord_id = foodrecordVO.getFrecord_id();

          ArrayList<FoodrecordDetailVO> detailVOS = this.foodrecordDetailProc.list(frecord_id);

          StringJoiner foodList = new StringJoiner(", ");
          int meal_calorie = 0, meal_carb = 0, meal_protein = 0, meal_fat = 0;
          for (FoodrecordDetailVO detailVO : detailVOS) {
            foodList.add(detailVO.getFood_name() + " " + detailVO.getQuantity_amount() + detailVO.getQuantity_unit());
            meal_calorie += detailVO.getCalories();
            meal_carb += detailVO.getCarbs();
            meal_protein += detailVO.getProtein();
            meal_fat += detailVO.getFat();
          }

          Map<String, Object> mealMap = Map.of(
                  "food_list", foodList.toString(),
                  "meal_calorie", meal_calorie,
                  "meal_carb", meal_carb,
                  "meal_protein", meal_protein,
                  "meal_fat", meal_fat
          );
          dayMap.put(meal, mealMap);
        } else {
          dayMap.put(meal, null);
        }
      }
      diet_actual.add(dayMap);
    }
    // -----------------------------------------------------------------------------------
    // "workout_recommend": [ 선택한 운동 루틴 정보 ]
    ArrayList<ExerciseDetailVO> exerciseDetailList = this.exerciseDetailProc.list_by_routine_id(routine_id);
    ArrayList<Map<String, Object>> workout_recommend = new ArrayList<>();

    for (int i = 0; i < 7; i++) {
      LocalDate curDate = start.plusDays(i);
      int ex_day = i + 1;

      ArrayList<Map<String, Object>> workoutList = new ArrayList<>();
      for (ExerciseDetailVO vo : exerciseDetailList) {
        if (vo.getEx_days() == ex_day) {
          Map<String, Object> workout = new LinkedHashMap<>();
          workout.put("name", vo.getExercise_name());
          workout.put("set_count", vo.getSet_cnt());
          workout.put("count_per_set", vo.getCnt());
          workout.put("unit", vo.getUnit());
          workout.put("kcal", vo.getKcal());
          workoutList.add(workout);
        }
      }

      Map<String, Object> dayMap = new LinkedHashMap<>();
      dayMap.put("date", curDate.toString());
      dayMap.put("workout_list", workoutList);
      workout_recommend.add(dayMap);
    }
    // --------------------------------------------------------------------------------------
    // "workout_actual": [ 실제 운동 기록 정보 ]
    ArrayList<Map<String, Object>> workout_actual = new ArrayList<>();

    for (int i = 0; i < 7; i++) {
      LocalDate curDate = start.plusDays(i);
      DateTimeFormatter dbFormatter = DateTimeFormatter.ofPattern("yy/MM/dd");
      String dateStr = curDate.format(dbFormatter);

      System.out.println("-> work_actual 파라미터: member_uuid=" + member_uuid + ", dateStr=" + dateStr);
      Map<String, Object> param = new HashMap<>();
      param.put("member_uuid", member_uuid);
      param.put("exrecord_date", dateStr);
      ExRecordVO exRecordVO = this.exRecordProc.findByMemberAndDate(param);
      System.out.println("-> exRecordVO: " + exRecordVO);

      Map<String, Object> dayMap = new HashMap<>();
      dayMap.put("date", dateStr);

      if (exRecordVO != null) {
        int exrecord_id = exRecordVO.getExrecord_id();

        ArrayList<ExRecordDetailVO> detailVOS = this.exRecordDetailProc.list(exrecord_id);

        ArrayList<Map<String, Object>> workoutList = new ArrayList<>();
        for (ExRecordDetailVO detailVO : detailVOS) {
          Map<String, Object> workout = new LinkedHashMap<>();
          workout.put("name", detailVO.getEx_name());
          workout.put("set_count", detailVO.getSet_cnt());
          workout.put("count_per_set", detailVO.getCnt());
          workout.put("unit", detailVO.getEx_unit());
          workoutList.add(workout);
        }

        dayMap.put("workout_list", workoutList);
      } else {
        dayMap.put("workout_list", new ArrayList<>());
      }

      workout_actual.add(dayMap);
    }

    // --------------------------------------------------------------------------------------


    // FastAPI 서버 URL
    String url = openai_ip + "/report";

    // HTTP 헤더 설정
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // 요청 바디에 담을 데이터
    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
//    body.put("weight", Integer.parseInt(src.get("weight").toString()));
    body.put("member_uuid", member_uuid);
    body.put("weight", weight);
    body.put("period_start", period_start);
    body.put("period_end", period_end);
    body.put("diet_recommend", diet_recommend);
    body.put("diet_actual", diet_actual);
    body.put("workout_recommend", workout_recommend);
    body.put("workout_actual", workout_actual);

    System.out.println("-> body: " + body);


    // HttpEntity로 헤더 + 바디 묶기
    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    // POST 요청 보내고, 결과를 String으로 받기
    String response = restTemplate.postForObject(url, requestEntity, String.class);
    System.out.println("-> response: " + response);

    session.setAttribute("reportResult", response);


    return response;
  }


  @GetMapping("/result")
  public String result(HttpSession session, Model model, HttpServletRequest request) {

    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();

      return "redirect:/member/login_msg?url="+url;
    }

    String resultJson = (String) session.getAttribute("reportResult");
    if (resultJson == null) {
      model.addAttribute("error", "데이터 없음");
      return "report/result";
    }

    JSONObject obj = new JSONObject(resultJson);
    model.addAttribute("period", obj.optString("period", ""));
    model.addAttribute("goal_score", obj.optInt("goal_score", 0));
    model.addAttribute("summary_text", obj.optString("summary_text", ""));
    model.addAttribute("score_detail", obj.optJSONArray("score_detail").toString());  // JSONArray
    model.addAttribute("main_issues", obj.optJSONArray("main_issues").toString());
    model.addAttribute("feedback", obj.optJSONArray("feedback").toString());
    model.addAttribute("next_goal", obj.optString("next_goal", ""));


    return "report/result";
  }

  @ResponseBody
  @PostMapping("/result")
  public String result(HttpSession session, @RequestBody Map<String, Object> body) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");
    JSONObject obj = new JSONObject();

    if (member_uuid == null) {
      obj.put("success", false);
      obj.put("message", "로그인이 필요합니다.");
      return obj.toString();
    }
    try {
      String rawResultJson = (String) body.get("raw_result_json");
      String reportName = (String) body.get("report_name");

      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode root = objectMapper.readTree(rawResultJson);

      String period = root.get("period").asText(""); // 2025-07-01 ~ 2025-07-08
      int goalScore = root.get("goal_score").asInt(0);
      String summaryText = root.get("summary_text").asText("");

      String[] periodArr = period.split("~");
      String periodStart = periodArr[0].trim();
      String periodEnd = periodArr[1].trim();

      JsonNode scoreArray = root.get("score_detail");
      int kcal_goal = 0, kcal_actual = 0;
      int protein_goal = 0, protein_actual = 0;
      int fat_goal = 0, fat_actual = 0;
      int carb_goal = 0, carb_actual = 0;
      int exercise_goal = 0, exercise_actual = 0;

      for (JsonNode item : scoreArray) {
        String name = item.get("item").asText();
        int goal = item.get("goal").asInt(0);
        int actual = item.get("actual").asInt(0);

        switch (name) {
          case "칼로리":  kcal_goal = goal; kcal_actual = actual; break;
          case "단백질":  protein_goal = goal; protein_actual = actual; break;
          case "지방":    fat_goal = goal; fat_actual = actual; break;
          case "탄수화물": carb_goal = goal; carb_actual = actual; break;
          case "운동":    exercise_goal = goal; exercise_actual = actual; break;
        }
      }

      ReportVO vo = new ReportVO();
      vo.setMember_uuid(member_uuid);
      vo.setReport_name(reportName);
      vo.setPeriod_start(periodStart);
      vo.setPeriod_end(periodEnd);
      vo.setSummary_text(summaryText);
      vo.setGoal_score(goalScore);
      vo.setKcal_goal(kcal_goal);
      vo.setKcal_actual(kcal_actual);
      vo.setProtein_goal(protein_goal);
      vo.setProtein_actual(protein_actual);
      vo.setFat_goal(fat_goal);
      vo.setFat_actual(fat_actual);
      vo.setCarb_goal(carb_goal);
      vo.setCarb_actual(carb_actual);
      vo.setExercise_goal(exercise_goal);
      vo.setExercise_actual(exercise_actual);
      vo.setFeedback_json(root.get("feedback").toString());


      vo.setRaw_result_json(rawResultJson);

      int cnt = this.reportProc.create(vo);

      if (cnt > 0) {
        obj.put("success", true);
        obj.put("message", "저장 성공");
      } else {
        obj.put("success", false);
        obj.put("message", "DB 저장 오류");
      }

    } catch (Exception e) {
      obj.put("success", false);
      obj.put("message", "서버 오류: " + e.getMessage());
    }

    return obj.toString();
  }


  @GetMapping("/list")
  public String list(@RequestParam(value = "keyword", required = false) String keyword,
                     @RequestParam(value = "now_page", required = false, defaultValue = "1") int now_page,
                     HttpSession session, Model model, HttpServletRequest request) {

    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();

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

    ArrayList<ReportVO> reportList = this.reportProc.searchPaging(param);
    int totalCount = this.reportProc.count(param);
    int totalPages = (int) Math.ceil(totalCount / (double) size);
    if (totalPages == 0) totalPages = 1;

    model.addAttribute("reportList", reportList);
    model.addAttribute("keyword", keyword);
    model.addAttribute("now_page", now_page);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("totalCount", totalCount);

    return "report/list";
  }

  @ResponseBody
  @PostMapping("/delete/{report_id}")
  public String delete(@PathVariable("report_id") int report_id, HttpSession session) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      return "redirect:/member/login";
    }

    int result = this.reportProc.delete(report_id);

    return result > 0 ? "success" : "fail";
  }

  @ResponseBody
  @PostMapping("/update")
  public String update(@RequestBody ReportVO reportVO, HttpSession session) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      return "redirect:/member/login";
    }

    reportVO.setMember_uuid(member_uuid);
    int result = this.reportProc.update(reportVO);

    return result > 0 ? "success" : "fail";
  }


  @GetMapping("/detail/{report_id}")
  public String detail(@PathVariable("report_id") int report_id, HttpSession session, Model model, HttpServletRequest request) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");
//    System.out.println("-> report_id : " + report_id);

    if (member_uuid == null) {
      String url = request.getRequestURI();

      return "redirect:/member/login_msg?url="+url;
    }

    ReportVO report = this.reportProc.read(report_id);
//    if (report == null || !Objects.equals(report.getMember_uuid(), member_uuid)){
//      return "redirect:/report/list";
//    }

    String rawJson = report.getRaw_result_json();
    ObjectMapper mapper = new ObjectMapper();

    try {
      JsonNode json = mapper.readTree(rawJson);

      model.addAttribute("period", json.path("period").asText());
      model.addAttribute("goal_score", json.path("goal_score").asInt());
      model.addAttribute("summary_text", json.path("summary_text").asText());
      model.addAttribute("next_goal", json.path("next_goal").asText());

      // JSON string으로 넘겨야 JS에서 JSON.parse로 사용 가능
      model.addAttribute("score_detail", json.path("score_detail").toString());
      model.addAttribute("main_issues", json.path("main_issues").toString());
      model.addAttribute("feedback", json.path("feedback").toString());
    } catch (Exception e) {
      e.printStackTrace();
      return "redirect:/report/list";
    }


    return "report/detail";
  }



}
