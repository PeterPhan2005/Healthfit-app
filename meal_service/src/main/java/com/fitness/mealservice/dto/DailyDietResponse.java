package com.fitness.mealservice.dto;

import com.fitness.mealservice.entity.Meal;
import lombok.Data;
import java.util.List;

@Data
public class DailyDietResponse {
    // --- PHẦN TRACKING (Real-time) ---
    private Double targetCalories;
    private Double caloriesConsumed;
    private Double remainingCalories;
    private String balanceStatus;  // "SURPLUS", "DEFICIT", "BALANCED"
    
    // Macro Breakdown - Current
    private Double currentProtein;
    private Double currentCarbs;
    private Double currentFat;
    private Double currentFiber;
    
    // Macro Breakdown - Target
    private Double targetProtein;
    private Double targetCarbs;
    private Double targetFat;
    private Double targetFiber;
    
    private String advice;
    
    // --- PHẦN GỢI Ý (Đã sắp xếp theo bữa) ---
    // Thay vì List<Meal> lộn xộn, ta chia rõ:
    private Meal breakfast;
    private Meal lunch;
    private Meal dinner;
    private Meal snack;
}
