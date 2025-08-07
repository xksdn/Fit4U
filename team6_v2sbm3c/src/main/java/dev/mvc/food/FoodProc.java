package dev.mvc.food;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
public class FoodProc implements FoodProcInter {

  @Autowired
  private FoodDAOInter foodDAO;

  @Override
  public int create(FoodVO foodVO) {
    int cnt = this.foodDAO.create(foodVO);

    return cnt;
  }

  @Override
  public ArrayList<FoodVO> list_all(int member_uuid) {
    ArrayList<FoodVO> list = this.foodDAO.list_all(member_uuid);

    return list;
  }

  @Override
  public ArrayList<FoodVO> search(Map<String, Object> params) {
    ArrayList<FoodVO> list = this.foodDAO.search(params);

    return list;
  }

  @Override
  public ArrayList<FoodVO> searchPaging(Map<String, Object> params) {
    ArrayList<FoodVO> list = this.foodDAO.searchPaging(params);

    return list;
  }

  @Override
  public int count(Map<String, Object> params) {
    int cnt = this.foodDAO.count(params);

    return cnt;
  }

  @Override
  public FoodVO read(int food_id) {
    FoodVO foodVO = this.foodDAO.read(food_id);

    return foodVO;
  }

  @Override
  public int update(FoodVO foodVO) {
    int cnt = this.foodDAO.update(foodVO);

    return cnt;
  }

  @Override
  public int delete(int food_id) {
    int cnt = this.foodDAO.delete(food_id);

    return cnt;
  }
  
  @Override
  public Map<String, Object> recent_food_summary(int member_uuid) {
    
    int count_flag = this.foodDAO.isExistFoodSummary(member_uuid);
    
    if(count_flag == 0) {
      HashMap<String, Object> map = new HashMap<>();
      map.put("daily_calorie_goal", new BigDecimal("0"));
      map.put("food_date", null);
      
      return map;
    }
    
    
    return foodDAO.recent_food_summary(member_uuid);
  }
}
