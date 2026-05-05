package com.fitness.mealservice.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class MealPlanResponseDTO {
    private UUID planId;
    private String userId;
    private Integer weeksDuration;
    private LocalDate startDate;
    private Boolean isActive;
    private List<MealSessionDTO> sessions;
    
    @Data
    public static class MealSessionDTO {
        private UUID sessionId;
        private Integer weekNumber;
        private String dayOfWeek;
        private LocalDate sessionDate;
        private Boolean isWorkoutDay;
        private Double tdee;
        private Double caloriesBurned;
        private Double targetCalories;
        private List<SessionMealDTO> meals;
    }
    
    @Data
    public static class SessionMealDTO {
        private UUID id;
        private String mealId;
        private String mealType;
        private String mealName;
        private String description;
        private Integer mealOrder;
        private Double plannedQuantity;
        private Double plannedCalories;
        private Double plannedProtein;
        private Double plannedCarbs;
        private Double plannedFat;
        private Double plannedFiber;
        private String completionStatus;
        private String unit;
        private String category;
        private List<String> tags;
    }
}
