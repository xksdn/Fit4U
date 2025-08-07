package dev.mvc.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public interface ChatProcInter {
  
  public NutritionInfoDTO make_NutritionInfoDTO(Map<String, Object> food_nutritionInfoList);
  
  public String check_text_type(int message_type);
  
  public ArrayList<TrainerChatSessionVO>getSessionListFromMemberUUID(Map<String, Object> params);
  
  public int toggleChatFavorite(int chat_session_id);
  
  public List<Map<String, Object>> getTrainerListFromMemberUUID(int member_uuid);
  
  public ArrayList<MessageHistoryDTO> selectMessageHistoryFromTrainerChatId(int trainer_chat_id);
  
  public int insertMessageFromMemberInput(String content, String content_Type, int token_use);
  
  
  /*
   * FAQ 채팅 또는 트레이너 채팅 시, AI(FAST API) 측에서 정상적으로 메세지가 왔을 때, 메세지 전송 저장
   */
  public int insertMessageSendFromLangChainResponse(int trainer_chat_id, int message_id);
  public int insertMessageSendFromLLAMAResponse(int faq_chat_id, int message_id);
  
  
  /*
   * message_id 로부터 message_content 를 읽어옴
   */
  
  public String selectMessageContentFromMessageID(int message_id);
  
  public int updateTrainerIdFromTrainerChatId(int trainer_chat_id, int trainer_id);
  
  public int createNewTrainerChatSession(Map <String, Object> params);

  public int deleteChatSessionFromTrainerChatId(int trainer_chat_id);
  
  public int countTrainerChatFromMemberUUID(int member_uuid);
  
  public ArrayList<Map<String, Object>> selectChooseableTrainerIDList();
  
  /*
   * IP_ID 또는 MEMBE_UUID가 들어 왔을 때 해당 ID가 FAQ가 저장 되어 있는 지 확인
   * 존재한다면 해당 FAQChatID를 리턴, 없다면 생성 된 FAQChatID를 리턴
   */
  
  public int getFaqChatId(String type, HttpSession session, HttpServletRequest request);
}
