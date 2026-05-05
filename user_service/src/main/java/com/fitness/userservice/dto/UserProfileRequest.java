package com.fitness.userservice.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.Set;

@Data
public class UserProfileRequest {
    private String userId; // Thêm userId để nhận từ Auth Service
    private String fullName;
    private String gender;
    private LocalDate dateOfBirth;
    private Double heightCm;
    private Double weightKg;
    private String activityLevel;
    
    // [NEW FIELD]
    private String goal; // Values: "LOSE_WEIGHT", "BUILD_MUSCLE", "MAINTAIN"
    
    // [NEW] Nhận list String từ FE (VD: ["KNEE_PAIN", "BACK_PAIN"])
    private Set<String> injuries;
    
    // [NEW] Địa điểm tập: "GYM", "HOME_BASIC", "HOME_NO_EQUIPMENT"
    private String trainingLocation;
}
