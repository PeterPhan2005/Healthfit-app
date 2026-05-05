package com.fitness.mealservice.dto;

import com.fitness.mealservice.entity.Meal;
import lombok.Data;

@Data
public class DailyMealPlanResponse {
    private String date;        // "2024-12-02"
    private String dayOfWeek;   // "MONDAY"
    private boolean isWorkoutDay;
    // Removed targetCalories - use /stats endpoints instead
    
    // Chia rõ 4 bữa
    private Meal breakfast;
    private Meal lunch;
    private Meal dinner;
    private Meal snack;
}
