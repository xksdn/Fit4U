package dev.mvc.food;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class FoodDetailProc implements FoodDetailProcInter{

  @Autowired
  private FoodDetailDAOInter foodDetailDAO;

  @Override
  public int create(FoodDetailVO foodDetailVO) {
    int cnt = this.foodDetailDAO.create(foodDetailVO);

    return cnt;
  }

  @Override
  public ArrayList<FoodDetailVO> list_all_week(int food_id) {
    ArrayList<FoodDetailVO> list = this.foodDetailDAO.list_all_week(food_id);

    return list;
  }

  @Override
  public ArrayList<FoodDetailVO> list_all_day(int food_id, int fday) {
    ArrayList<FoodDetailVO> list = this.foodDetailDAO.list_all_day(food_id, fday);

    return list;
  }

  @Override
  public int update_day_one_meal(FoodDetailVO foodDetailVO) {
    int cnt = this.foodDetailDAO.update_day_one_meal(foodDetailVO);

    return cnt;
  }

  @Override
  public int delete(int food_id) {
    return this.foodDetailDAO.delete(food_id);
  }
}
