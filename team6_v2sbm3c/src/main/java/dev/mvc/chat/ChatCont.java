package dev.mvc.chat;

import java.sql.Timestamp;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.mvc.member.MemberProcInter;
import dev.mvc.record.food.FoodrecordDetailProcInter;
import dev.mvc.record.food.FoodrecordDetailVO;
import dev.mvc.record.food.FoodrecordProcInter;
import dev.mvc.record.food.FoodrecordVO;
import dev.mvc.tool.LLMKey;
import dev.mvc.tool.Tool;
import dev.mvc.tool.Upload;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/chat")
public class ChatCont {

  private final RestTemplate restTemplate;

  private final String openai_ip = "http://121.78.128.122:8000";


  @Autowired
  @Qualifier("dev.mvc.chat.ChatProc")
  private ChatProcInter chatProc;
  
  @Autowired
  @Qualifier("dev.mvc.member.MemberProc")
  private MemberProcInter memberProc;

  @Autowired
  private FoodrecordProcInter foodrecordProc;

  @Autowired
  private FoodrecordDetailProcInter foodrecordDetailProc;

  public ChatCont(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }
  

  @GetMapping(value = "/analysisfood")
  public String analysisPicture_form(Model model, @RequestParam(name = "file_name") String file_name) {

    model.addAttribute("file_name", file_name);

    return "chat/analysisfood";
  }

  @GetMapping(value = "/upload_image")
  public String upload_image_form() {
    return "chat/upload_image";
  }

  @PostMapping(value = "upload_image")
  public String upload_image_proc(RedirectAttributes ra,
      @RequestParam(name = "member_input_food_image", defaultValue = "") MultipartFile food_image) {
    String file1 = "";
    String file1saved = "";
    String thumb1 = "";

    String upDir = this.getFoodAnalysisFilePath();
    MultipartFile mf = food_image;
    file1 = mf.getOriginalFilename();

    long size1 = mf.getSize();

    if (size1 > 0 && Tool.checkUploadFile(file1)) {
      file1saved = Upload.saveFileSpring(mf, upDir);

      if (Tool.isImage(file1saved)) {
        thumb1 = Tool.preview(upDir, file1saved, 300, 200);

        ra.addAttribute("file_name", file1saved);
        System.out.println("passed");
        System.out.println("file1saved" + file1saved);
        return "redirect:/chat/analysisfood";
      }

    }
    return "member/create";
  }

  @PostMapping(value = "/analysisPicture")
  @ResponseBody
  public ArrayList<NutritionInfoDTO> analysisPicture(@RequestBody String json_src) {

    JSONObject obj = new JSONObject(json_src);
    System.out.println("obj : " + obj);
    String analysis_type = obj.getString("analysis_type");
    String url = openai_ip + "/analysis_" + analysis_type + "Picture";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("image_path", this.getFoodAnalysisFilePath() + obj.get("file_name"));

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    // POST 요청 보내고, 결과를 String으로 받기
    Map<String, Map<String, Object>> response = restTemplate.postForObject(url, requestEntity, Map.class);

    System.out.println("response type : " + response.getClass().getSimpleName());

    System.out.println("response type key: " + response.keySet());

    ArrayList<NutritionInfoDTO> list = new ArrayList<>();

    for (String key : response.keySet()) {
      list.add(chatProc.make_NutritionInfoDTO(response.get(key)));
    }

    System.out.println("list : " + list);

    return list;
  }

  // 메세지 타입 필요(라마 인덱스 쪽으로 갈지, 랭체인 쪽으로 갈지 검사)
  @PostMapping(value = "send_text_message", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String send_text_message(HttpSession session, HttpServletRequest request, @RequestBody String json_src) {
    System.out.println("send_text_message passed");

    JSONObject obj = new JSONObject(json_src);
    
    int trainer_chat_id = 0;
    int faq_chat_id = 0;

    String type = chatProc.check_text_type(obj.getInt("message_type")); //트레이너 채팅에서 온 메세지 인지, FAQ메세지 인지 확인
    String url = openai_ip + "/sendmessage_" + type;

    int message_id = this.chatProc.insertMessageFromMemberInput((String) obj.get("content"), "TEXT", 0);
    
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("message_id", message_id);
    body.put("content_type", "TEXT");
    
    //메세지 아이디만 보내는 것으로 수정이 필요하다!!!!
    if (type.toUpperCase() == "langchain" || type.equalsIgnoreCase("langchain")) {
      body.put("member_uuid", session.getAttribute("member_uuid"));
      body.put("trainer_chat_id", obj.get("trainer_chat_id"));
    } else if(type.toUpperCase() == "llama" || type.equalsIgnoreCase("llama")) {
      System.out.println("llama passed");
      String is_member = this.memberProc.isMemberFromSession(session); 
      System.out.println("is member : " + is_member);
      faq_chat_id = this.chatProc.getFaqChatId(is_member, session, request);
      body.put("faq_chat_id", faq_chat_id);
    }

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    int inserted_message_Id = restTemplate.postForObject(url, requestEntity, Integer.class);

    System.out.println("inserted_message_Id : " + inserted_message_Id);

    int success_flag;
    JSONObject response = new JSONObject();
    
    if (type.toUpperCase() == "langchain" || type.equalsIgnoreCase("langchain")) {
      System.out.println("langchain passed ?");
      success_flag = this.chatProc.insertMessageSendFromLangChainResponse((int) obj.get("trainer_chat_id"),
          inserted_message_Id);
      response.put("success_flag", success_flag);
    } else {
      System.out.println("llama passed ?");
      success_flag = this.chatProc.insertMessageSendFromLLAMAResponse(faq_chat_id, inserted_message_Id);
      response.put("res", this.chatProc.selectMessageContentFromMessageID(inserted_message_Id));
    }

    return response.toString();

  }

  // AI 헬스 트레이너와의 채팅
  @GetMapping(value = "ai_chat")
  public String ai_chat_form(HttpSession session, HttpServletRequest request) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");

    if (member_uuid == null) {
      String url = request.getRequestURI();

      return "redirect:/member/login_msg?url="+url;
    }

    return "chat/trainer_chat";
  }

  @PostMapping(value = "select_sorted_chat_session_list")
  @ResponseBody
  public ArrayList<TrainerChatSessionVO> sort_chat_session_proc(HttpSession session,
      @RequestBody Map<String, Object> params) {

    System.out.println("params : " + params);
    params.put("member_uuid", session.getAttribute("member_uuid"));

    ArrayList<TrainerChatSessionVO> list = this.chatProc.getSessionListFromMemberUUID(params);

    System.out.println("list : " + list);
    return list;

  }

  @PostMapping(value = "toggleChatFavorite")
  @ResponseBody
  public String toggleChatFavorite(@RequestBody String json_src) {

    System.out.println("toggleChatFavorite : " + json_src);

    JSONObject obj = new JSONObject(json_src);

    int chat_session_id = obj.getInt("trainer_chat_id");

    System.out.println("chat_session_id : " + chat_session_id);

    int success_flag = this.chatProc.toggleChatFavorite(chat_session_id);

    JSONObject response = new JSONObject();
    response.put("success_flag", success_flag);

    System.out.println("response : " + response);

    return response.toString();

  }

  @PostMapping(value = "getTrainerList")
  @ResponseBody
  public String getTrainerList(HttpSession session) {
    System.out.println("getTrainerList called");

    int member_uuid = (int) session.getAttribute("member_uuid");
    List<Map<String, Object>> trainer_name_list = this.chatProc.getTrainerListFromMemberUUID(member_uuid);

    JSONObject response = new JSONObject();
    response.put("trainer_name_list", trainer_name_list);

    System.out.println("response : " + response);

    return response.toString();
  }

  @PostMapping(value = "getMessageHistory", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String getMessageHistory_proc(HttpSession session, @RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    System.out.println("getMEssageHIstory : " + obj.toString());

    System.out.println("trinaer_chat_id : " + obj.getInt("trainer_chat_id"));
//    int member_uuid = (int)session.getAttribute("member_uuid");
    int trainer_chat_id = obj.getInt("trainer_chat_id");
    System.out.println("trinaer_chat_id2 : " + trainer_chat_id);

    ArrayList<MessageHistoryDTO> MessageHIstoryList = this.chatProc
        .selectMessageHistoryFromTrainerChatId(trainer_chat_id);

    JSONObject response = new JSONObject();
    response.put("MessageHIstoryList", MessageHIstoryList);

    System.out.println("response : " + response);

    return response.toString();

  }

  @PostMapping(value = "changeTrainerFromChatSession")
  @ResponseBody
  public String changeTrainerFromChatSession_proc(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    int new_trainer_id = obj.getInt("trainer_id");
    int trainer_chat_id = obj.getInt("trainer_chat_id");
    
    System.out.println("changeTrainerFromChatSession : new trainer_id " + new_trainer_id );
    System.out.println("changeTrainerFromChatSession : trainer_chat_id " + trainer_chat_id );

    int success_flag = this.chatProc.updateTrainerIdFromTrainerChatId(trainer_chat_id, new_trainer_id);

    JSONObject response = new JSONObject();
    response.put("success_flag", success_flag);

    return response.toString();

  }

  @PostMapping(value = "createNewTrainerChatSession")
  @ResponseBody
  public String createNewTrainerChatSession_proc(HttpSession session, @RequestBody Map<String, Object> params) {

    JSONObject response = new JSONObject();

    int TrainerChatSessionNum = this.chatProc.countTrainerChatFromMemberUUID((int) session.getAttribute("member_uuid"));
    if (TrainerChatSessionNum > 10) {
      response.put("trainer_chat_id", -1); // res 0 은 만들 수 없음을 의미
      System.out.println("response : " + response);
      return response.toString();
    }

    params.put("member_uuid", session.getAttribute("member_uuid"));
    if (params.get("trainer_chat_title") == null || params.get("trainer_chat_title").equals("")) {
      params.put("trainer_chat_title", generateChatTitleFromContent((String) params.get("content")));
    }

    int created_NewChatSessionID = this.chatProc.createNewTrainerChatSession(params);

    response.put("trainer_chat_id", created_NewChatSessionID);

    System.out.println("response : " + response);

    return response.toString();

  }

  public String generateChatTitleFromContent(String content) {
    String url = openai_ip + "/generateChatTitle";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("content", content);

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    String chat_title = restTemplate.postForObject(url, requestEntity, String.class);

    return chat_title;

  }

  @PostMapping(value = "selectChooseableTrainerIDList")
  @ResponseBody
  public String selectChooseableTrainerIDList_proc() {
    System.out.println("selectChooseableTrainerIDList passed");
    ArrayList<Map<String, Object>> trainer_id_name_list = this.chatProc.selectChooseableTrainerIDList();
    
    JSONObject response = new JSONObject();
    response.put("trainer_name_list" , trainer_id_name_list);
    return response.toString();

  }

  @PostMapping(value = "deleteTrainerChatSession")
  @ResponseBody
  public String deleteTrainerChatSession_proc(@RequestBody String json_src) {

    JSONObject obj = new JSONObject(json_src);
    int trainer_chat_id = obj.getInt("trainer_chat_id");

    int success_flag = this.chatProc.deleteChatSessionFromTrainerChatId(trainer_chat_id);

    JSONObject response = new JSONObject();
    response.put("success_flag", success_flag);

    return response.toString();
  }

  @PostMapping(value = "testForCharsetType")
  @ResponseBody
  public String testForCharsetType(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);
    String test = obj.getString("test");

    JSONObject response = new JSONObject();
    response.put("test2", test);

    return response.toString();
  }

  @PostMapping(value = "recordFoodInfo")
  @ResponseBody
  public String recordFoodInfo(HttpSession session, @RequestBody Map<String, Object> params) {

//    int member_uuid = (int)session.getAttribute("member_uuid"); 
    int member_uuid = 21; // 수정필요
    JSONObject response = new JSONObject();

    FoodrecordVO foodrecordVO = new FoodrecordVO();
    foodrecordVO.setMember_uuid(member_uuid);
    String dateStr = (String) params.get("date");
    Timestamp timestamp = Timestamp.valueOf(dateStr.replace("T", " "));
    foodrecordVO.setFrecord_date(timestamp);
    foodrecordVO.setMeal_type((String) params.get("meal_type"));

    int success_flag = 0;
    try {
      success_flag = this.foodrecordProc.create(foodrecordVO);
      System.out.println("foodrecordVO : " + foodrecordVO);
    } catch (Exception e) {
      response.put("sucess_flag", success_flag);
      return response.toString();
    }

    int inserted_foodrecord_frecord_id = foodrecordVO.getFrecord_id();

    List<Map<String, Object>> food_list = (List<Map<String, Object>>) params.get("food_list");

    for (Map<String, Object> food_info : food_list) {

      FoodrecordDetailVO foodrecordDetailVO = new FoodrecordDetailVO();
      foodrecordDetailVO.setFood_name((String) food_info.get("food_name"));
      foodrecordDetailVO.setFrecord_id(inserted_foodrecord_frecord_id);
      foodrecordDetailVO.setCalories((int) food_info.get("calories"));
      foodrecordDetailVO.setProtein((int) food_info.get("protein"));
      foodrecordDetailVO.setCarbs((int) food_info.get("totalCarbohydrate"));
      foodrecordDetailVO.setFat((int) food_info.get("totalFat"));
      foodrecordDetailVO.setQuantity_unit((String) food_info.get("quantity_unit"));
      foodrecordDetailVO.setQuantity_amount((int) food_info.get("quantity_amount"));
      this.foodrecordDetailProc.create(foodrecordDetailVO);
    }

    response.put("sucess_flag", success_flag);
    System.out.println("recordFoodInfo : " + success_flag);
    return response.toString();

  }

  @PostMapping(value = "translateLangFromText")
  @ResponseBody
  public String translateLang(@RequestBody String json_src) {
    JSONObject obj = new JSONObject(json_src);

    String current_language = obj.getString("current_language");
    String target_language = obj.getString("target_language");
    String content = obj.getString("content");

    String url = openai_ip + "/translateLangFromText";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    Map<String, Object> body = new HashMap<>();
    body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
    body.put("content", content);
    body.put("current_language", current_language);
    body.put("target_language", target_language);

    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    String translated_content = restTemplate.postForObject(url, requestEntity, String.class);

    return translated_content;

  }
  
  public String getFoodAnalysisFilePath() {
    String osName = System.getProperty("os.name").toLowerCase();
    String path = "";
    
    if (osName.contains("win")) { // Windows
      path = "C:\\kd\\deploy\\images\\food_analysis\\";
      // System.out.println("Windows: " + path);
    } else if (osName.contains("mac")) { // MacOS
      path = "/Users/yourusername/deploy/images/food_analysis/";
      // System.out.println("MacOS: " + path);
    } else { // Linux
      path = "/home/ubuntu/deploy/images/food_analysis/";
      // System.out.println("Linux: " + path);
    }
    
    return path;
  }

}
