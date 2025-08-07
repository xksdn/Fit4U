package dev.mvc.food;

import java.util.ArrayList;

public interface FoodDetailProcInter {

  /**
   * 세부 식단 생성
   * @param foodDetailVO
   * */
  public int create(FoodDetailVO foodDetailVO);

  /**
   * 일주일 식단 목록
   * @param food_id
   * */
  public ArrayList<FoodDetailVO> list_all_week(int food_id);

  /**
   * 하루 식단 조회
   * @param food_id, fday
   * */
  public ArrayList<FoodDetailVO> list_all_day(int food_id, int fday);



  /**
   * 한끼 식단 수정
   * @param foodDetailVO
   * */
  public int update_day_one_meal(FoodDetailVO foodDetailVO);


  /**
   * 식단 삭제
   * @param food_id
   * */
  public int delete(int food_id);

}
