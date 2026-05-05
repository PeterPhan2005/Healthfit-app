package com.fitness.userservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
public class UserProfile {
    
    @Id
    @Column(name = "user_id")
    private String userId; // UUID String (Nhận từ Auth Service)
    
    private String fullName;
    
    @Enumerated(EnumType.STRING)
    private Gender gender;
    
    private LocalDate dateOfBirth;
    private Double heightCm;
    private Double weightKg;
    
    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel;
    
    // [NEW FIELD] - Quan trọng cho Workout Service
    @Enumerated(EnumType.STRING)
    private FitnessGoal goal;
    
    private Double tdee;
    
    // [NEW] Danh sách chấn thương
    // Dùng Set để không bị trùng lặp (ví dụ lỡ chọn 2 lần đau lưng)
    @ElementCollection(targetClass = InjuryType.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "user_injuries", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "injury")
    private Set<InjuryType> injuries = new HashSet<>();
    
    // [NEW] Địa điểm tập - Thay thế list equipment phức tạp
    @Enumerated(EnumType.STRING)
    private TrainingLocation trainingLocation;
    
    // ========== ENUMS ==========
    
    public enum Gender {
        MALE, FEMALE
    }
    
    public enum FitnessGoal {
        LOSE_WEIGHT,    // Giảm cân
        MAINTAIN,       // Giữ cân
        BUILD_MUSCLE    // Tăng cơ
    }
    
    public enum ActivityLevel {
        SEDENTARY(1.2),
        LIGHTLY_ACTIVE(1.375),
        MODERATELY_ACTIVE(1.55),
        VERY_ACTIVE(1.725),
        EXTRA_ACTIVE(1.9);
        
        public final double multiplier;
        
        ActivityLevel(double multiplier) {
            this.multiplier = multiplier;
        }
    }
    
    public enum InjuryType {
        NONE,           // Không chấn thương
        LOWER_BACK,     // Đau lưng dưới (Tránh Deadlift, Rowing sai tư thế)
        UPPER_BACK,     // Đau lưng trên
        NECK,           // Đau cổ (Tránh Crunch gập cổ)
        SHOULDER,       // Đau vai (Tránh Overhead Press)
        ELBOW,          // Đau khuỷu tay (Tennis elbow - Tránh Skullcrusher)
        WRIST,          // Đau cổ tay (Tránh Push-up, Heavy Bench)
        HIP,            // Đau hông
        KNEE,           // Đau đầu gối (Tránh Squat nặng, Jump)
        ANKLE           // Đau cổ chân (Tránh chạy, nhảy dây)
    }
    
    public enum TrainingLocation {
        GYM,                // Có tất cả: Machine, Barbell, Dumbbell...
        HOME_BASIC,         // Có ít đồ: Dumbbell, Resistance Band
        HOME_NO_EQUIPMENT   // Không có gì: Chỉ tập Bodyweight
    }
}
