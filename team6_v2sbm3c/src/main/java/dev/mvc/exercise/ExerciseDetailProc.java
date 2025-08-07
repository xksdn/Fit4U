package dev.mvc.exercise;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ExerciseDetailProc implements ExerciseDetailProcInter{

  @Autowired
  private ExerciseDetailDAOInter exerciseDetailDAO;

  @Override
  public int create(ExerciseDetailVO exerciseDetailVO) {
    int cnt = this.exerciseDetailDAO.create(exerciseDetailVO);

    return cnt;
  }

  @Override
  public ArrayList<ExerciseDetailVO> list_by_routine_id(int routine_id) {
    ArrayList<ExerciseDetailVO> list = this.exerciseDetailDAO.list_by_routine_id(routine_id);

    return list;
  }

  @Override
  public ArrayList<ExerciseDetailVO> list_all_day(int exercise_id, int ex_days) {
    ArrayList<ExerciseDetailVO> list = this.exerciseDetailDAO.list_all_day(exercise_id, ex_days);

    return list;
  }

  @Override
  public int delete(int routine_id) {
    int cnt = this.exerciseDetailDAO.delete(routine_id);

    return cnt;
  }
}
