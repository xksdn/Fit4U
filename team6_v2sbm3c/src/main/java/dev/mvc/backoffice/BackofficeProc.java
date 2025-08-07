package dev.mvc.backoffice;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dev.mvc.contents.ContentsVO;
import dev.mvc.contents.dto.ContentsDTO;
import dev.mvc.exercise.ExerciseVO;
import dev.mvc.exercise.dto.ExerciseDTO;
import dev.mvc.food.FoodVO;
import dev.mvc.food.dto.FoodDTO;
import dev.mvc.reply.ReplyVO;
import dev.mvc.reply.dto.ReplyDTO;

@Component("dev.mvc.backoffice.BackofficeProc")
public class BackofficeProc implements BackofficeProcInter {
  
  @Autowired
  private BackofficeDAOInter backofficeDAO;
  
  @Override
  public ArrayList<ContentsDTO> contents_list(Map<String, Object> data) {
    ArrayList<ContentsDTO> list=this.backofficeDAO.contents_list(data);
    return list;
  }
    
  @Override
  public ArrayList<ReplyDTO> reply_list(Map<String, Object> data) {
    ArrayList<ReplyDTO> list=this.backofficeDAO.reply_list(data);
    return list;
  }
  
  @Override
  public ArrayList<ExerciseDTO> exercise_list(Map<String, Object> data) {
    ArrayList<ExerciseDTO> list=this.backofficeDAO.exercise_list(data);
    return list;
  }
      
  @Override
  public ArrayList<FoodDTO> food_list(Map<String, Object> data) {
    ArrayList<FoodDTO> list=this.backofficeDAO.food_list(data);
    return list;
  }
  
  @Override
  public int getContentsNoByReplyNo(int routine_id) {
    int cnt = this.backofficeDAO.getContentsNoByReplyNo(routine_id);
    return cnt;
  }
}