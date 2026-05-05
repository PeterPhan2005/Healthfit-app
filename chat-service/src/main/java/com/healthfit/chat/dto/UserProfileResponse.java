package com.healthfit.chat.dto;

import lombok.Data;

@Data
public class UserProfileResponse {
    private String userId;
    private String fullName;
    private Double tdee;
    private Double bmi;
    private String message;
    private String goal;
    private String activityLevel;
}
