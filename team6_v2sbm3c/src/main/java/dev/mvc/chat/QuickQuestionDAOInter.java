package dev.mvc.chat;

public interface QuickQuestionDAOInter {
  
  public int createQuickQuestionFromQuickQuestionVO(QuickQuestionVO quickQuestionVO);
  
  public int selectQuickQuestionVOFromQuickQuestionID(int quick_question_id);

}
