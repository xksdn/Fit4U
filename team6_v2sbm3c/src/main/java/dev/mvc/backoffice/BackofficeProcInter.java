package dev.mvc.backoffice;

import java.util.ArrayList;
import java.util.Map;

import dev.mvc.contents.ContentsVO;
import dev.mvc.contents.dto.ContentsDTO;
import dev.mvc.exercise.ExerciseVO;
import dev.mvc.exercise.dto.ExerciseDTO;
import dev.mvc.food.FoodVO;
import dev.mvc.food.dto.FoodDTO;
import dev.mvc.reply.ReplyVO;
import dev.mvc.reply.dto.ReplyDTO;

public interface BackofficeProcInter {
  public ArrayList<ContentsDTO> contents_list(Map<String, Object> data);

  public ArrayList<ReplyDTO> reply_list(Map<String, Object> data);

  public ArrayList<ExerciseDTO> exercise_list(Map<String, Object> data);

  public ArrayList<FoodDTO> food_list(Map<String, Object> data);
  
  public int getContentsNoByReplyNo(int reply_id);
}