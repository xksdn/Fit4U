package dev.mvc.food;

import java.util.ArrayList;
import java.util.Map;

public interface FoodDAOInter {

  /**
   * 식단 생성 메서드
   * @param foodVO
   * */
  public int create(FoodVO foodVO);

  /**
   * 전체 목록
   * */
  public ArrayList<FoodVO> list_all(int member_uuid);

  /**
   * 검색 목록
   * */
  public ArrayList<FoodVO> search(Map<String, Object> params);


  /**
   * 검색 + 페이징
   * */
  public ArrayList<FoodVO> searchPaging(Map<String, Object> params);

  /**
   * 페이징 카운트
   * */
  public int count(Map<String, Object> params);

  /**
   * 특정 식단 조회
   * @param member_uuid, food_id
   * */
  public FoodVO read(int food_id);

  /**
   * 식단 수정
   * @param foodVO
   * */
  public int update(FoodVO foodVO);

  /**
   * 식단 삭제
   * @param food_id
   * */
  public int delete(int food_id);
  
  public Map<String, Object> recent_food_summary(int member_uuid);
  
  /*
   * 해당 회원이 음식 요약을 했었는지 검사
   */
  
  public int isExistFoodSummary(int member_uuid);

}
