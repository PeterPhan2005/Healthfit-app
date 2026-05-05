package com.healthfit.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {
    private String userId;
    private String fullName;
    private Double tdee;
    private Double bmi;
    private String message;
    private String goal;
    private String activityLevel;
}
