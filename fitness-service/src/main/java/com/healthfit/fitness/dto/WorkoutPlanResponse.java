package com.healthfit.fitness.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutPlanResponse {
    
    private Long id;
    private String userId; // UUID from Auth Service
    private Integer weeksDuration;
    private String goal; // LOSING_WEIGHT, GAIN_MUSCLE, STRENGTH, BODY_RECOMP, MAINTENANCE
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDateTime createdAt;
    
    // Nested sessions data
    private List<WorkoutWeekResponse> weeks;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WorkoutWeekResponse {
        private Integer weekNumber;
        private List<WorkoutSessionResponse> sessions;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WorkoutSessionResponse {
        private Long id;
        private Integer weekNumber;
        private String dayOfWeek;
        private LocalDate sessionDate; // Ngày cụ thể để tập
        private Integer sessionOrder;
        private Integer estimatedDurationMinutes;
        private Integer totalCaloriesBurned; // Tổng calories của session (sum từ exercises)
        private List<SessionExerciseResponse> exercises;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SessionExerciseResponse {
        private Long id;
        private Long exerciseId;
        private String exerciseName;
        private Integer exerciseOrder;
        
        // Exercise classification
        private String exerciseType; // COMPOUND, ISOLATION, CARDIO, FLEXIBILITY, PLYOMETRIC
        private String primaryMuscleGroup; // CHEST, BACK, LEGS, SHOULDERS, ARMS, ABS, GLUTES, CARDIO
        
        // For strength exercises
        private Integer sets;
        private Integer reps;
        private java.math.BigDecimal weightKg; // Weight for this session
        private Integer restSeconds; // Rest time between sets
        
        // For cardio exercises
        private Integer durationMinutes;
        private java.math.BigDecimal distanceKm;
        private String targetPace;
        
        // Calories and completion
        private Integer caloriesBurned; // Calories cho exercise này
        private String completionStatus; // PENDING, COMPLETED, FAILED, CANCELED
    }
}
