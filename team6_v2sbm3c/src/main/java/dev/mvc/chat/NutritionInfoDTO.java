package dev.mvc.chat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString @AllArgsConstructor @NoArgsConstructor
public class NutritionInfoDTO {
  
  private String foodName;
  private String brandName;
  private int servingQty;
  private String servingUnit;
  private double servingWeightGrams;
  private double calories;
  private double totalFat;
  private double saturatedFat;
  private double cholesterol;
  private double sodium;
  private double totalCarbohydrate;
  private double dietaryFiber;
  private double sugars;
  private double protein;
  private double potassium;
  private double phosphorus; 

}
