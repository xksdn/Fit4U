package dev.mvc.record.exercise;

import dev.mvc.record.food.FoodrecordDetailVO;

import java.util.ArrayList;

public interface ExRecordDetailProcInter {

  /**
   * 새로운 운동 기록 항목(디테일) 생성
   * */
  public int create(ExRecordDetailVO exRecordDetailVO);


  /**
   * 상세 항목 전체 조회
   * */
  public ArrayList<ExRecordDetailVO> list(int exrecord_id);


  /**
   * 특정 항목 조회
   * */
  public ExRecordDetailVO read(int exitem_id);


  /**
   * 항목 수정
   * */
  public int update(ExRecordDetailVO exRecordDetailVO);


  /**
   * 항목 삭제
   * */
  public int delete(int exitem_id);


  /**
   * 운동 전체 항목 삭제
   * */
  public int deleteByRecord(int exrecord_id);
}
