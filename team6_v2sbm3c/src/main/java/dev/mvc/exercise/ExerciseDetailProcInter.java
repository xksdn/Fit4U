package dev.mvc.exercise;

import java.util.ArrayList;

public interface ExerciseDetailProcInter {

  public int create(ExerciseDetailVO exerciseDetailVO);

  public ArrayList<ExerciseDetailVO> list_by_routine_id(int routine_id);

  public ArrayList<ExerciseDetailVO> list_all_day(int exercise_id, int ex_days);

  public int delete(int routine_id);

}
