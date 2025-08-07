package dev.mvc.calendar;

import java.util.ArrayList;

public interface CalendarProcInter {

  /**
   * 등록
   * @param calendarVO
   * */
  public int create(CalendarVO calendarVO);


  /**
   * 전체 목록
   * */
  public ArrayList<CalendarVO> list_all();


  /**
   * 조회
   * */
  public CalendarVO read(int cal_id);


  /**
   * 캘린더 글 수정
   * */
  public int update(CalendarVO calendarVO);


  /**
   * 캘린더 글 삭제
   * */
  public int delete(int cal_id);


  /**
   * 특정 달 조회
   * */
  public ArrayList<CalendarVO> list_calendar(String cal_date);


  /**
   * 특정 날짜 조회
   * */
  public ArrayList<CalendarVO> list_calenda_day(String cal_date);

}
