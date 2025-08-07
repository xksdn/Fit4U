package dev.mvc.chat;

import java.util.ArrayList;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatDAOInter {
  
  public ArrayList<Integer> select_session_from_member_uuid(int member_uuid);
  
  public ArrayList<TrainerChatSessionVO> selectTrainerChatSessionByMemberUuid(Map<String, Object> params);
  
  public int update_to_favorite_N_chat_session(int chat_session_id);
  public int update_to_favorite_Y_chat_session(int chat_session_id);
  public int updateQuickQuestionIsVisibleYtoN(int quick_question_id);
  public int updateQuickQuestionIsVisibleNtoY(int quick_question_id);
  
  public String selectFavoriteFromTrainerChatId(int chat_session_id);
  
  public ArrayList<Integer> selectTrainerIdListByMemberUuid(int member_uuid);
  
  public ArrayList<TrainerVO> selectTrainerInfoFromTrainerID(int trainer_id);
  
  public Map<String, Object> selectTrainerIdAndNameFromTrainerID(int trainer_id);
  
  public ArrayList<MessageHistoryDTO> selectMessageHistoryFromTrainerChatId(int trainer_chat_id);
  
  public ArrayList<Integer> selectQuickQuestionIDsFromTrainerChatID(int trainer_chat_id);
  
  public int insertMessageFromMemberInput(MessageVO messageVO);
  
  public int selectTrainerIDFromTrainerChatID(int chat_session_id);
  
  public int insertMessageSendFromLangChainResponse(MessageSendVO messageSendVO);
  
  /*
   * 채팅 시 마다 메세지가 성공적으로 전송 되었을 때, 채팅 내 메시지 전송 갯수를 +1 또는 -1 하는 함수
   */
  public int increaseTrainerChatMessageCount(int trainer_chat_id);
  public int decreaseTrainerChatMessageCount(int trainer_chat_id);
  public int increaseFAQChatMessageCount(int faq_chat_id);
  
  /*
   * message_id 로 부터 message_content 를 읽어오는 함수
   */
  public String selectMessageContentFromMessageID(int message_id);
  
  
  public int updateTrainerIdFromTrainerChatIdAndTrainerId(Map<String, Integer> params);
  
  public int insertNewTrainerChatSessionFrom(TrainerChatSessionVO trainerChatSessionVO);
  
  public int countTrainerChatFromMemberUUID(int member_uuid);
  
  public int updateTrainerChatVisibleYtoNFromTrainerChatID(int trainer_chat_id);
  
  public int updateChatTitleFromTrainerChatIDAndNewChatTitle(Map<String, Object> params);
  
  public ArrayList<Map<String, Object>> selectChooseableTrainerIDAndNameList();
  
  /*
   * member_uuid 를 통해 FAQ_chat_id 갯수 조회
   */
  public int countFAQChatIDFromMemberUUID(int member_uuid);
  
  /*
   * ip_id 를 통해 FAQ_chat_id 갯수 조회
   */
  public int countFAQChatIDFromIPID(int ip_id);
  
  /*
   * member_uuid 또는 ip_id 를 통해 FAQChatSession 레코드 생성
   */
  public int insertFAQChatIDFromIpId(FaqChatSessionVO faqChatSessionVO);
  public int insertFAQChatIDFromMemberUUID(FaqChatSessionVO faqChatSessionVO);
  
  /*
   * ip_id 를 통해 FAQ_CHAT_ID 조회
   */
  
  public int selectFAQChatIdFromIpID(int ip_id);
  
  /*
   * member_uuid 를 통해 FAQ_CHAT_ID 조회
   */
  public int selectFAQChatIdFromMemberUUID(int member_uuid);
  /*
   * 메세지가 정상적으로 FASTAPI측에서 전달 되었을 때, 전송 처리 저장
   */
  public int insertMessageSendFromLLAMAResponse(MessageSendVO messageSendVO);
}
