package com.fitness.mealservice.dto;

import lombok.Data;
import java.util.Set;

/**
 * DTO for User Profile data from User Service
 */
@Data
public class UserProfileResponse {
    private String userId;
    private String fullName;
    private String gender;
    private String dateOfBirth;
    private Double heightCm;
    private Double weightKg;
    private Double tdee;
    private Double bmi;
    private String message;
    
    private String goal;               // LOSE_WEIGHT, MAINTAIN, BUILD_MUSCLE
    private String activityLevel;      // SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE, EXTRA_ACTIVE
    private Set<String> injuries;      
    private String trainingLocation;   // GYM, HOME_BASIC, HOME_NO_EQUIPMENT
    
    /**
     * Calculate adjusted TDEE based on goal
     * LOSE_WEIGHT: -500 calories
     * BUILD_MUSCLE: +300 calories
     * MAINTAIN: no change
     */
    public Double getAdjustedTdee() {
        if (tdee == null) return 2000.0;
        
        switch (goal != null ? goal : "MAINTAIN") {
            case "LOSE_WEIGHT":
                return tdee - 500;
            case "BUILD_MUSCLE":
                return tdee + 300;
            default:
                return tdee;
        }
    }
}
