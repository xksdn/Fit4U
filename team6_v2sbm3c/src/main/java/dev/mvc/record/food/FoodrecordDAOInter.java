package dev.mvc.record.food;

import java.util.ArrayList;
import java.util.Map;

public interface FoodrecordDAOInter {

  /**
   * 새로운 식사 기록 헤더 생성
   * */
  public int create(FoodrecordVO foodrecordVO);


  /**
   * 한 회원의 전체 기록 조회
   * */
  public ArrayList<FoodrecordVO> list(int member_uuid);


  /**
   * 특정 식사 기록 조회
   * */
  public FoodrecordVO read (int frecord_id);

  /**
   * 특정 조건에 맞는 식사 기록 조회
   * */
  public FoodrecordVO findByMemberAndDateAndMeal(Map<String, Object> param);


  /**
   * 식사 기록 헤더 수정
   * */
  public int update(FoodrecordVO foodrecordVO);


  /**
   * 식사 기록 헤더 삭제
   * */
  public int delete(int frecord_id);



}
