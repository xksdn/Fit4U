package dev.mvc.exercise;

import java.util.ArrayList;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface ExerciseDAOInter {

  /**
   * 루틴 생성 메서드
   * @param exerciseVO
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
   * @param member_uuid, routine_id
   * */
  public ExerciseVO read(
      @Param("member_uuid") int member_uuid,
      @Param("routine_id") int routine_id);

  /**
   * 루틴명 수정
   * @param exerciseVO
   * */
  public int updateRoutineName(ExerciseVO exerciseVO);

  /**
   * 루틴 삭제
   * @param routine_id
   * */
  public int delete(int routine_id);
  
  /**
   * 루틴 수 조회
   * @param routine_id
   * */
  public Map<String, Object> get_routine_summary(int member_uuid);

}


