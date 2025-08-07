package dev.mvc.record.food;

import java.util.ArrayList;

public interface FoodrecordDetailDAOInter {

  /**
   * 새로운 식사 기록 항목(디테일) 생성
   * */
  public int create(FoodrecordDetailVO foodrecordDetailVO);


  /**
   * 한 끼 상세 항목 전체 조회
   * */
  public ArrayList<FoodrecordDetailVO> list(int frecord_id);


  /**
   * 특정 항목 조회
   * */
  public FoodrecordDetailVO read(int fitem_id);


  /**
   * 항목 수정
   * */
  public int update(FoodrecordDetailVO foodrecordDetailVO);


  /**
   * 항목 삭제
   * */
  public int delete(int fitem_id);


  /**
   * 한 끼 전체 항목 삭제
   * */
  public int deleteByRecord(int frecord_id);




}
