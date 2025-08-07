package dev.mvc.chat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import dev.mvc.ip.IpProcInter;
import dev.mvc.ip.IpVO;
import dev.mvc.tool.LLMKey;
import dev.mvc.tool.Tool;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Component("dev.mvc.chat.ChatProc")
public class ChatProc implements ChatProcInter {

  @Autowired
  private ChatDAOInter chatDAO;

  @Autowired
  @Qualifier("dev.mvc.ip.IpProc")
  private IpProcInter ipProc;

  private final int llama_type = 0;
  private final int langchain_type = 1;

  @Override
  public NutritionInfoDTO make_NutritionInfoDTO(Map<String, Object> food_nutritionInfoList) {
    return new NutritionInfoDTO((String) food_nutritionInfoList.get("food_name"),
        (String) food_nutritionInfoList.get("brand_name"),
        food_nutritionInfoList.get("serving_qty") != null
            ? ((Number) food_nutritionInfoList.get("serving_qty")).intValue()
            : 0,
        (String) food_nutritionInfoList.get("serving_unit"),
        food_nutritionInfoList.get("serving_weight_grams") != null
            ? ((Number) food_nutritionInfoList.get("serving_weight_grams")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_calories") != null
            ? ((Number) food_nutritionInfoList.get("nf_calories")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_total_fat") != null
            ? ((Number) food_nutritionInfoList.get("nf_total_fat")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_saturated_fat") != null
            ? ((Number) food_nutritionInfoList.get("nf_saturated_fat")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_cholesterol") != null
            ? ((Number) food_nutritionInfoList.get("nf_cholesterol")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_sodium") != null
            ? ((Number) food_nutritionInfoList.get("nf_sodium")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_total_carbohydrate") != null
            ? ((Number) food_nutritionInfoList.get("nf_total_carbohydrate")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_dietary_fiber") != null
            ? ((Number) food_nutritionInfoList.get("nf_dietary_fiber")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_sugars") != null
            ? ((Number) food_nutritionInfoList.get("nf_sugars")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_protein") != null
            ? ((Number) food_nutritionInfoList.get("nf_protein")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_potassium") != null
            ? ((Number) food_nutritionInfoList.get("nf_potassium")).doubleValue()
            : 0.0,
        food_nutritionInfoList.get("nf_p") != null ? ((Number) food_nutritionInfoList.get("nf_p")).doubleValue() : 0.0);
  }

  @Override
  public String check_text_type(int message_type) {
    /**
     * @Author : soldesk
     * @Date : 2025. 7. 3.
     * @Method : check_text_type
     * @use : 메세지 타입에 따라 fastapi 호출을 달리하기 위하기 위해 타입을 검사 후, 대상 타입을 리턴
     * @return : 0 -> llama, 1 -> langchain
     */
    if (message_type == llama_type) {
      return "llama";
    }

    else if (message_type == langchain_type) {
      return "langchain";
    }

    else {
      return "error";
    }

  }

  @Override
  public ArrayList<TrainerChatSessionVO> getSessionListFromMemberUUID(Map<String, Object> params) {

    String titleOrder = (String) params.get("titleOrder");
    if (titleOrder == null || titleOrder == "" || titleOrder.equals("")) {
      titleOrder = "DESC";
      params.put("titleOrder", titleOrder);
    }

    String dateOrder = (String) params.get("dateOrder");
    if (dateOrder == null || dateOrder == "" || dateOrder.equals("")) {
      dateOrder = "DESC";
      params.put("dateOrder", dateOrder);
    }

    System.out.println("params_proc : " + params);
    ArrayList<TrainerChatSessionVO> session_id_list = this.chatDAO.selectTrainerChatSessionByMemberUuid(params);

    return session_id_list;

  }

  @Override
  public int toggleChatFavorite(int chat_session_id) {

    System.out.println("toggle_chatFavorite passed");

    String favorite_status = this.chatDAO.selectFavoriteFromTrainerChatId(chat_session_id);

    System.out.println("chat_session_id : favorite_status = " + chat_session_id + " : " + favorite_status);

    int success_flag = 0;

    if (favorite_status == "Y" || favorite_status.equalsIgnoreCase("Y")) {
      success_flag = this.chatDAO.update_to_favorite_N_chat_session(chat_session_id);
    } else if (favorite_status == "N" || favorite_status.equalsIgnoreCase("N")) {
      success_flag = this.chatDAO.update_to_favorite_Y_chat_session(chat_session_id);
    } else {
      success_flag = 0;
    }

    System.out.println("success_flag : " + success_flag);

    return success_flag;

  }

  @Override
  public List<Map<String, Object>> getTrainerListFromMemberUUID(int member_uuid) {

    ArrayList<Integer> trainer_id_list = this.chatDAO.selectTrainerIdListByMemberUuid(member_uuid);
    List<Map<String, Object>> trainer_name_list = new ArrayList<>();

    for (int trainer_id : trainer_id_list) {
      Map<String, Object> trainerNameMap = this.chatDAO.selectTrainerIdAndNameFromTrainerID(trainer_id);
      trainer_name_list.add(trainerNameMap);
    }

    return trainer_name_list;

  }

  @Override
  public ArrayList<MessageHistoryDTO> selectMessageHistoryFromTrainerChatId(int trainer_chat_id) {

    ArrayList<MessageHistoryDTO> message_history_list = this.chatDAO
        .selectMessageHistoryFromTrainerChatId(trainer_chat_id);
    return message_history_list;

  }

  @Override
  public int insertMessageFromMemberInput(String content, String content_Type, int token_use) {

    MessageVO messageVO = new MessageVO();
    messageVO.setMessage_content(content);
    messageVO.setMessage_content_type(content_Type);
    messageVO.setMessage_token_use(token_use);

    this.chatDAO.insertMessageFromMemberInput(messageVO);

    return messageVO.getMessage_id();
  }

  @Override
  public int insertMessageSendFromLangChainResponse(int trainer_chat_id, int message_id) {

    int success_flag = 0;

    MessageSendVO messageSendVO = new MessageSendVO();
    messageSendVO.setTrainer_chat_id(trainer_chat_id);
    messageSendVO.setMessage_id(message_id);

    System.out.println("messagesendVO : " + messageSendVO);

    success_flag = this.chatDAO.insertMessageSendFromLangChainResponse(messageSendVO);

    if (success_flag == 1) {
      this.chatDAO.increaseTrainerChatMessageCount(trainer_chat_id);
    }

    return success_flag;
  }

  @Override
  public int insertMessageSendFromLLAMAResponse(int faq_chat_id, int message_id) {

    int success_flag = 0;

    MessageSendVO messageSendVO = new MessageSendVO();
    messageSendVO.setFaq_chat_id(faq_chat_id);
    messageSendVO.setMessage_id(message_id);

    System.out.println("messagesendVO : " + messageSendVO);

    success_flag = this.chatDAO.insertMessageSendFromLLAMAResponse(messageSendVO);

    if (success_flag == 1) {
      this.chatDAO.increaseFAQChatMessageCount(faq_chat_id);
    }

    return success_flag;
  }

  /**
   * @Author : soldesk
   * @Date : 2025. 6. 13.
   * @Method : updateTrainerIdFromTrainerChatId
   * @use : trainer_chat_id : 채팅 세션 아이디(PK), trainer_id : 트레이너 아이디(PK)
   * @return : return 0 업데이트 실패, 1 업데이트 성공;
   */
  @Override
  public int updateTrainerIdFromTrainerChatId(int trainer_chat_id, int trainer_id) {

    int old_trainer_id = this.chatDAO.selectTrainerIDFromTrainerChatID(trainer_chat_id);

    if (old_trainer_id == trainer_id) {
      return 0;
    } else {
      Map<String, Integer> map = new HashMap<>();
      map.put("trainer_chat_id", trainer_chat_id);
      map.put("trainer_id", trainer_id);
      this.chatDAO.updateTrainerIdFromTrainerChatIdAndTrainerId(map);
      return 1;
    }

  }

  @Override
  public int createNewTrainerChatSession(Map<String, Object> params) {

    TrainerChatSessionVO trainerChatSessionVO = new TrainerChatSessionVO();

    trainerChatSessionVO.setMember_uuid((int) params.get("member_uuid"));
    trainerChatSessionVO.setTrainer_chat_title((String) params.get("trainer_chat_title"));
    trainerChatSessionVO.setTrainer_chat_seq(1); // 추후 수정이 필요한 코드

    if (params.get("trainer_id") == null || (int) params.get("trainer_id") == 0) {
      trainerChatSessionVO.setTrainer_id(1);
    }

    this.chatDAO.insertNewTrainerChatSessionFrom(trainerChatSessionVO);

    return trainerChatSessionVO.getTrainer_chat_id();
  }

  @Override
  public int deleteChatSessionFromTrainerChatId(int trainer_chat_id) {
    int success_flag = 0;

    try {
      success_flag = this.chatDAO.updateTrainerChatVisibleYtoNFromTrainerChatID(trainer_chat_id);

    } catch (Exception e) {
      System.out.println("chat-proc deleteChatSessionFromTrainerChatId error");
    }

    return success_flag;
  }

  @Override
  public int countTrainerChatFromMemberUUID(int member_uuid) {
    // member_uuid로 회원이 몇개의 채팅 세션을 가지고 있는지 검사

    int ChatSessionNum = this.chatDAO.countTrainerChatFromMemberUUID(member_uuid);
    return ChatSessionNum;

  }

  @Override
  public ArrayList<Map<String, Object>> selectChooseableTrainerIDList() {
    ArrayList<Map<String, Object>> trainer_id_list = this.chatDAO.selectChooseableTrainerIDAndNameList();
    return trainer_id_list;
  }

  @Override
  public int getFaqChatId(String type, HttpSession session, HttpServletRequest request) {
//  String ip_address = getClientIp(request);
    String ip_address = "121.78.128.113";
    int ip_id;
    int count_flag = this.ipProc.check_ip_exists(ip_address);

    if (type == Tool.NON_MEMBER) {

      if (count_flag != 0) {
        // 아이피 주소에 대한 아이피 아이디가 있다면 해당 ip_id 로 초기화
        ip_id = this.ipProc.ip_address_to_ip_id(ip_address);
      } else {
        // 없다면 레코드를 생성하고 nextval 로 생성 된 ip_id 로 초기화
        IpVO ipVO = new IpVO();
        Map<String, Object> map = this.ipProc.getIpInfo(ip_address);
        ipVO.setIp_address((String) map.get("query"));
        ipVO.setIp_country_name((String) map.get("country"));
        ipVO.setIp_country_code((String) map.get("countryCode"));
        ipVO.setIp_region_name((String) map.get("regionName"));
        ipVO.setIp_region_code((String) map.get("region"));
        ipVO.setIp_city_name((String) map.get("city"));
        ipVO.setIp_isp((String) map.get("isp"));

        this.ipProc.createJoinIPRecord(ipVO);

        ip_id = ipVO.getIp_id();
      }

      if (FAQChatIDIsExistFromIpID(ip_id)) {
        System.out.println("FAQChatIDIsExistFromIpID(ip_id) : " + FAQChatIDIsExistFromIpID(ip_id));
        System.out.println("this.chatDAO.selectFAQChatIdFromIpID(ip_id) : " + this.chatDAO.selectFAQChatIdFromIpID(ip_id));
        return this.chatDAO.selectFAQChatIdFromIpID(ip_id);
      }

      FaqChatSessionVO faqChatSessionVO = new FaqChatSessionVO();
      faqChatSessionVO.setIp_id(ip_id);

      this.chatDAO.insertFAQChatIDFromIpId(faqChatSessionVO);
      return faqChatSessionVO.getFaq_chat_id();

    } else if (type == Tool.MEMBER) {
      int member_uuid = (int) session.getAttribute("member_uuid");
      ip_id = this.ipProc.ip_address_to_ip_id(ip_address);

      if (FAQChatIDIsExistFromMemberUUID(member_uuid)) {
        return this.chatDAO.selectFAQChatIdFromMemberUUID(member_uuid);
      }

      FaqChatSessionVO faqChatSessionVO = new FaqChatSessionVO();
      faqChatSessionVO.setIp_id(ip_id);
      faqChatSessionVO.setMember_uuid(member_uuid);

      this.chatDAO.insertFAQChatIDFromMemberUUID(faqChatSessionVO);
      return faqChatSessionVO.getFaq_chat_id();

    }

    return 0; // 오류 발생

  }

  public boolean FAQChatIDIsExistFromMemberUUID(int member_uuid) {
    int count_flag = this.chatDAO.countFAQChatIDFromMemberUUID(member_uuid);
    if (count_flag != 0) {
      return true;
    }

    return false;
  }

  public boolean FAQChatIDIsExistFromIpID(int ip_id) {
    int count_flag = this.chatDAO.countFAQChatIDFromIPID(ip_id);
    if (count_flag != 0) {
      return true;
    }

    return false;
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

  @Override
  public String selectMessageContentFromMessageID(int message_id) {
    return this.chatDAO.selectMessageContentFromMessageID(message_id);
  }

}
