package dev.mvc.record.food;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class FoodrecordDetailProc implements FoodrecordDetailProcInter{

  @Autowired
  private FoodrecordDetailDAOInter detailDAO;

  @Override
  public int create(FoodrecordDetailVO foodrecordDetailVO) {
    int cnt = this.detailDAO.create(foodrecordDetailVO);

    return cnt;
  }

  @Override
  public ArrayList<FoodrecordDetailVO> list(int frecord_id) {
    ArrayList<FoodrecordDetailVO> list = this.detailDAO.list(frecord_id);

    return list;
  }

  @Override
  public FoodrecordDetailVO read(int fitem_id) {
    FoodrecordDetailVO foodrecordDetailVO = this.detailDAO.read(fitem_id);

    return foodrecordDetailVO;
  }

  @Override
  public int update(FoodrecordDetailVO foodrecordDetailVO) {
    int cnt = this.detailDAO.create(foodrecordDetailVO);

    return cnt;
  }

  @Override
  public int delete(int fitem_id) {
    int cnt = this.detailDAO.delete(fitem_id);

    return cnt;
  }

  @Override
  public int deleteByRecord(int frecord_id) {
    int cnt = this.detailDAO.deleteByRecord(frecord_id);

    return cnt;
  }
}
