package dev.mvc.record.food;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;

@Service
public class FoodrecordProc implements FoodrecordProcInter {

  @Autowired
  private FoodrecordDAOInter foodrecordDAO;


  @Override
  public int create(FoodrecordVO foodrecordVO) {
    int cnt = this.foodrecordDAO.create(foodrecordVO);

    return cnt;
  }

  @Override
  public ArrayList<FoodrecordVO> list(int member_uuid) {
    ArrayList<FoodrecordVO> list = this.foodrecordDAO.list(member_uuid);


    return list;
  }

  @Override
  public FoodrecordVO read(int frecord_id) {
    FoodrecordVO foodrecordVO = this.foodrecordDAO.read(frecord_id);

    return foodrecordVO;
  }

  @Override
  public FoodrecordVO findByMemberAndDateAndMeal(Map<String, Object> param) {
    return this.foodrecordDAO.findByMemberAndDateAndMeal(param);
  }

  @Override
  public int update(FoodrecordVO foodrecordVO) {
    int cnt = this.foodrecordDAO.update(foodrecordVO);

    return cnt;
  }

  @Override
  public int delete(int frecord_id) {
    int cnt = this.foodrecordDAO.delete(frecord_id);

    return cnt;
  }
}
