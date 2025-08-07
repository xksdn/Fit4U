package dev.mvc.exercise;

import java.util.ArrayList;
import java.util.Map;

public interface ExerciseProcInter {

  /**
   * 루틴 생성 메서드
   * @param foodVO
   * */
  public int create(ExerciseVO exerciseVO);

  /**
   * 전체 목록
   * */
  public ArrayList<ExerciseVO> list_all(int member_uuid);


  /**
   * 검색 목록
   * */
  public ArrayList<ExerciseVO> search(Map<String, Object> params);


  /**
   * 검색 + 페이징
   * */
  public ArrayList<ExerciseVO> searchPaging(Map<String, Object> params);

  /**
   * 페이징 카운트
   * */
  public int count(Map<String, Object> params);


  /**
   * 특정 루틴 조회
   * @param food_id
   * */
  public ExerciseVO read(int member_uuid, int routine_id);

  /**
   * 루틴 수정
   * @param foodVO
   * */
  public int updateRoutineName(ExerciseVO exerciseVO);

  /**
   * 루틴 삭제
   * @param food_id
   * */
  public int delete(int routine_id);

  public Map<String, Object> get_routine_summary(int member_uuid);
}
