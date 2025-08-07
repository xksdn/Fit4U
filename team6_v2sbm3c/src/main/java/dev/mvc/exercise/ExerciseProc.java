package dev.mvc.exercise;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;

@Service
public class ExerciseProc implements ExerciseProcInter {

  @Autowired
  private ExerciseDAOInter exerciseDAO;

  @Override
  public int create(ExerciseVO exerciseVO) {
    int cnt = this.exerciseDAO.create(exerciseVO);

    return cnt;
  }

  @Override
  public ArrayList<ExerciseVO> list_all(int member_uuid) {
    ArrayList<ExerciseVO> list = this.exerciseDAO.list_all(member_uuid);

    return list;
  }

  @Override
  public ArrayList<ExerciseVO> search(Map<String, Object> params) {
    ArrayList<ExerciseVO> list = this.exerciseDAO.search(params);

    return list;
  }

  @Override
  public ArrayList<ExerciseVO> searchPaging(Map<String, Object> params) {
    ArrayList<ExerciseVO> list = this.exerciseDAO.searchPaging(params);

    return list;
  }

  @Override
  public int count(Map<String, Object> params) {
    int cnt = this.exerciseDAO.count(params);

    return cnt;
  }

  @Override
  public ExerciseVO read(int member_uuid, int routine_id) {
    ExerciseVO exerciseVO = this.exerciseDAO.read(member_uuid, routine_id);

    return exerciseVO;
  }

  @Override
  public int updateRoutineName(ExerciseVO exerciseVO) {
    int cnt = this.exerciseDAO.updateRoutineName(exerciseVO);

    return cnt;
  }

  @Override
  public int delete(int routine_id) {
    int cnt = this.exerciseDAO.delete(routine_id);

    return cnt;
  }
  
  @Override
  public Map<String, Object> get_routine_summary(int member_uuid) {
      return exerciseDAO.get_routine_summary(member_uuid);
  }
}
