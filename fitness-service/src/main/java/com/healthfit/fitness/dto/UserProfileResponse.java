package com.healthfit.fitness.dto;

import lombok.Data;
import java.util.Set;

/**
 * DTO for User Profile data from User Service
 */
@Data
public class UserProfileResponse {
    private String userId;
    private String fullName;
    private String activityLevel;      // SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE, EXTRA_ACTIVE
    private Set<String> injuries;      // LOWER_BACK, KNEE, SHOULDER, etc.
    private String trainingLocation;   // GYM, HOME_BASIC, HOME_NO_EQUIPMENT
    
    // Not used by Fitness Service (used by Meal Service)
    private String goal;               // LOSE_WEIGHT, MAINTAIN, BUILD_MUSCLE
    private Double tdee;
    private Double bmi;
}
