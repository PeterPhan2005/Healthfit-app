package com.fitness.userservice.dto;

import lombok.Data;
import java.util.Set;

@Data
public class UserProfileResponse {
    private String userId;
    private String fullName;
    private String gender;
    private String dateOfBirth; // ISO format: yyyy-MM-dd
    private Double heightCm;
    private Double weightKg;
    private Double tdee;
    private Double bmi;
    private String message;
    
    // [NEW FIELDS] - Trả về để Frontend hiển thị hoặc gọi Workout Service
    private String goal;
    private String activityLevel; // Return raw enum string for Frontend logic
    
    // [NEW] Trả về danh sách chấn thương
    private Set<String> injuries;
    
    // [NEW] Địa điểm tập
    private String trainingLocation;
}
