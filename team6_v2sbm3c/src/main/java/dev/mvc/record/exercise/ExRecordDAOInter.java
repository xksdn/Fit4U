package dev.mvc.record.exercise;

import dev.mvc.record.food.FoodrecordVO;

import java.util.ArrayList;
import java.util.Map;

public interface ExRecordDAOInter {


  /**
   * 운동 기록 헤더 생성
   * */
  public int create(ExRecordVO exRecordVO);


  /**
   * 한 회원의 전체 기록 조회
   * */
  public ArrayList<ExRecordVO> list(int member_uuid);


  /**
   * 특정 운동 기록 조회
   * */
  public ExRecordVO read (int exrecord_id);


  /**
   * 특정 조건에서 운동 기록 조회
   * */
  public ExRecordVO findByMemberAndDate (Map<String, Object> param);

  /**
   * 운동 기록 헤더 수정
   * */
  public int update(ExRecordVO exRecordVO);


  /**
   * 운동 기록 헤더 삭제
   * */
  public int delete(int exrecord_id);



}
