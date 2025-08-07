package dev.mvc.calendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CalendarProc implements CalendarProcInter{

  @Autowired
  private CalendarDAOInter calendarDAO;

  @Override
  public int create(CalendarVO calendarVO) {
    int cnt = this.calendarDAO.create(calendarVO);

    return cnt;
  }

  @Override
  public ArrayList<CalendarVO> list_all() {
    ArrayList<CalendarVO> list = this.calendarDAO.list_all();

    return list;
  }

  @Override
  public CalendarVO read(int cal_id) {
    CalendarVO calendarVO = this.calendarDAO.read(cal_id);

    return calendarVO;
  }

  @Override
  public int update(CalendarVO calendarVO) {
    int cnt = this.calendarDAO.update(calendarVO);

    return cnt;
  }

  @Override
  public int delete(int cal_id) {
    int cnt = this.calendarDAO.delete(cal_id);

    return cnt;
  }

  @Override
  public ArrayList<CalendarVO> list_calendar(String cal_date) {
    ArrayList<CalendarVO> list = this.calendarDAO.list_calendar(cal_date);

    return list;
  }

  @Override
  public ArrayList<CalendarVO> list_calenda_day(String cal_date) {
    ArrayList<CalendarVO> list = this.calendarDAO.list_calenda_day(cal_date);

    return list;
  }
}
