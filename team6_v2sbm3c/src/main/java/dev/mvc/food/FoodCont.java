package dev.mvc.food;


import dev.mvc.food.dto.DetailDTO;
import dev.mvc.food.dto.FoodDTO;
import dev.mvc.member_info.Member_infoProcInter;
import dev.mvc.member_info.Member_infoVO;
import dev.mvc.tool.LLMKey;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import oracle.jdbc.proxy.annotation.Post;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.*;
import java.util.stream.IntStream;

import dev.mvc.tool.Tool;

@RequestMapping("/food")
@Controller
public class FoodCont {

  @Autowired
  private FoodProcInter foodProc;

  @Autowired
  private FoodDetailProcInter foodDetailProc;


  @Autowired
  @Qualifier("dev.mvc.member_info.Member_infoProc")
  private Member_infoProcInter member_infoProc;



  private final RestTemplate restTemplate;

//  private final String openai_ip = "http://localhost:8000";
  private final String openai_ip = "http://121.78.128.122:8000";

  public FoodCont(RestTemplate restTemplate) {
    System.out.println("-> FoodCont created.");
    this.restTemplate = restTemplate;
  }

  @GetMapping("/create")
  public String create(HttpSession session,
                       Model model,
                       HttpServletRequest request,
                       RedirectAttributes ra)
  {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      model.addAttribute("code", Tool.FOOD_CREATE_LOGIN);

      String url = request.getRequestURI();
//      model.addAttribute("url", url);
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);
    model.addAttribute("member_infoVO", member_infoVO);

    return "food/create";
  }

  @ResponseBody
  @PostMapping(value = "/create", produces = "application/json; charset=UTF-8")
  public String create(HttpSession session, @RequestBody String json_src) {
    System.out.println("-> json_src:  " + json_src);
    JSONObject src = new JSONObject(json_src); // String -> JSON

    // FastAPI 서버 URL
    String url = openai_ip + "/food";

    // HTTP 헤더 설정
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // 요청 바디에 담을 데이터
    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("height", Integer.parseInt(src.get("height").toString()));
    body.put("weight", Integer.parseInt(src.get("weight").toString()));
    body.put("age", Integer.parseInt(src.get("age").toString()));
    body.put("gender", src.get("gender"));
    body.put("activity_level", src.get("activity_level"));
    body.put("diet_conditions", src.get("diet_conditions"));
    body.put("health_conditions", src.get("health_conditions"));
    body.put("goal", src.get("goal"));

    // HttpEntity로 헤더 + 바디 묶기
    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    // POST 요청 보내고, 결과를 String으로 받기
    String response = restTemplate.postForObject(url, requestEntity, String.class);
    System.out.println("-> response: " + response);

    String goal = (String) body.get("goal");
    String activity_level = (String) body.get("activity_level");
    Integer height = (Integer) body.get("height");
    Integer weight = (Integer) body.get("weight");
    Integer age = (Integer) body.get("age");
    String gender = (String) body.get("gender");


//    System.out.println("-> goal: " + goal);
//    System.out.println("-> activity_level: " + activity_level);

    session.setAttribute("goal", goal);
    session.setAttribute("activity_level", activity_level);
    session.setAttribute("height", height);
    session.setAttribute("weight", weight);
    session.setAttribute("age", age);
    session.setAttribute("gender", gender);


    return response;
  }


  @GetMapping("/result")
  public String result(HttpSession session, Model model, HttpServletRequest request,
                       RedirectAttributes ra) {

    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {

      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url=/food/create";
    }

    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);
    model.addAttribute("member_infoVO", member_infoVO);
    model.addAttribute("goal", session.getAttribute("goal"));
    model.addAttribute("activity_level", session.getAttribute("activity_level"));

    System.out.println("-> goal: " + session.getAttribute("goal"));
    System.out.println("-> activity_level: " + session.getAttribute("activity_level"));

    return "food/result";
  }


  @ResponseBody
  @PostMapping(value = "/result", produces = "application/json; charset=UTF-8")
  public String result_proc(HttpSession session, Model model,
                            @RequestBody FoodDTO dto, HttpServletRequest request,
                            RedirectAttributes ra) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();

      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    FoodVO foodVO = new FoodVO();
    foodVO.setMember_uuid(member_uuid);
    foodVO.setFood_name(dto.getFood_name());
    foodVO.setFood_goal(dto.getFood_goal());
    foodVO.setDaily_calorie_goal(dto.getDaily_calorie_goal());



    int cnt = this.foodProc.create(foodVO);

    if (cnt != 1) {
      model.addAttribute("code", Tool.FOODSAVE_FAIL);
      return "msg";
    }

    int savedFoodId = foodVO.getFood_id();

    for (DetailDTO d : dto.getFood_details()) {
      FoodDetailVO detailVO = new FoodDetailVO();
      detailVO.setFood_id(savedFoodId);
      detailVO.setFday(d.getFday());
      detailVO.setFood_type(d.getFood_type());
      detailVO.setFood_list(d.getFood_list());
      detailVO.setMeal_calorie(d.getMeal_calorie());
      detailVO.setMeal_carb(d.getMeal_carb());
      detailVO.setMeal_protein(d.getMeal_protein());
      detailVO.setMeal_fat(d.getMeal_fat());

      this.foodDetailProc.create(detailVO);
    }

    JSONObject obj = new JSONObject();
    obj.put("success", true);
    obj.put("message", "식단 저장 성공");
    return obj.toString();

//    return "redirect:/member/mypage";
  }


  @GetMapping("/list")
  public String list(@RequestParam(value = "keyword", required = false) String keyword,
                     @RequestParam(value = "now_page", required = false, defaultValue = "1") int now_page,
                     HttpSession session, Model model, HttpServletRequest request,
                     RedirectAttributes ra) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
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

    ArrayList<FoodVO> foodList = this.foodProc.searchPaging(param);
    int totalCount = foodProc.count(param);
    int totalPages = (int) Math.ceil(totalCount / (double) size);
    if (totalPages == 0) totalPages = 1;


    model.addAttribute("foodList", foodList);
    model.addAttribute("keyword", keyword);
    model.addAttribute("now_page", now_page);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("totalCount", totalCount);

//    ArrayList<FoodVO> foodList = this.foodProc.list_all(member_uuid);
//    model.addAttribute("foodList", foodList);

    return "food/list";
  }

  @GetMapping("/detail/{food_id}")
  public String read(@PathVariable("food_id") int food_id, HttpSession session,
                     Model model, HttpServletRequest request,
                     RedirectAttributes ra) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");
    System.out.println("food id : " + food_id);
    
    if (member_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }
    

    FoodVO foodVO = this.foodProc.read(food_id);
    
    System.out.println("food detail login passed : ");
    ArrayList<FoodDetailVO> detailVOS = this.foodDetailProc.list_all_week(food_id);
    Member_infoVO member_infoVO = this.member_infoProc.read(member_uuid);

    // 1) 요일/끼니별 음식 및 칼로리 맵 가공
    List<String> mealTypes = Arrays.asList("breakfast", "lunch", "dinner")
            .stream()
            .map(s -> s.trim().toLowerCase().intern()) // intern을 붙이면 JVM 상에서 같은 인스턴스로 처리
            .toList();
    List<String> daysKor = Arrays.asList("월요일", "화요일", "수요일", "목요일", "금요일", "토요일", "일요일");

    Map<Integer, Map<String, List<String>>> mealItems = new HashMap<>();
    Map<Integer, Map<String, Integer>> mealCalories = new HashMap<>();
    for (int day = 1; day <= 7; day++) {
      final String key = String.valueOf(day);
      final int today = day;
      Map<String, List<String>> meals = new HashMap<>();
      Map<String, Integer> calMap = new HashMap<>();
      for (String type : mealTypes) {
        FoodDetailVO vo = detailVOS.stream()
                .filter(d -> d.getFday() == today && d.getFood_type().equals(type))
                .findFirst().orElse(null);
        if (vo != null) {
          List<String> foodList = Arrays.stream(vo.getFood_list().split(","))
                  .map(String::trim)
                  .toList();
          meals.put(type.trim().toLowerCase().intern(), foodList);
          calMap.put(type.trim().toLowerCase().intern(), vo.getMeal_calorie());
        } else {
          meals.put(type.trim().toLowerCase().intern(), new ArrayList<>());
          calMap.put(type, 0);
        }
      }
      mealItems.put(Integer.valueOf(key), meals);
      mealCalories.put(Integer.valueOf(key), calMap);
    }


    // 일일 칼로리 합계
    Map<Integer, Integer> dailyCalories = new HashMap<>();
    for (int day = 1; day <= 7; day++) {
      final int today = day;
      int sum = detailVOS.stream()
              .filter(vo -> vo.getFday() == today)
              .mapToInt(FoodDetailVO::getMeal_calorie)
              .sum();
      dailyCalories.put(day, sum);
    }

    // 주간 통계
    int weeklyTotal = detailVOS.stream().mapToInt(FoodDetailVO::getMeal_calorie).sum();
    int weeklyAvg = (weeklyTotal / 7);
    int mealCount = detailVOS.size();

    model.addAttribute("foodVO", foodVO);
    model.addAttribute("detailVOS", detailVOS);
    model.addAttribute("member_infoVO", member_infoVO);

    model.addAttribute("mealTypes", mealTypes);
    model.addAttribute("daysKor", daysKor);

    model.addAttribute("mealItems", mealItems);        // 요일-끼니별 음식 리스트
    model.addAttribute("mealCalories", mealCalories);  // 요일-끼니별 칼로리
    model.addAttribute("dailyCalories", dailyCalories);// 요일별 총 칼로리

    model.addAttribute("weeklyTotal", weeklyTotal);
    model.addAttribute("weeklyAvg", weeklyAvg);
    model.addAttribute("mealCount", mealCount);



    return "food/detail";
  }

  @ResponseBody
  @PostMapping("/delete/{food_id}")
  public String delete(@PathVariable("food_id") int food_id, HttpSession session,
                       HttpServletRequest request, RedirectAttributes ra) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    this.foodDetailProc.delete(food_id);

    int result = this.foodProc.delete(food_id);
    return result > 0 ? "success" : "fail";

  }


  @ResponseBody
  @PostMapping("/update")
  public String update(@RequestBody FoodVO foodVO, HttpSession session,
                       HttpServletRequest request, RedirectAttributes ra) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }

    foodVO.setMember_uuid(member_uuid);
    this.foodProc.update(foodVO);

    return "success";
  }


}
