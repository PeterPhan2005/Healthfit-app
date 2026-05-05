package com.healthfit.fitness.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for workout log
 */
@Data
@Builder
public class WorkoutLogResponse {
    
    private Long id;
    private Long sessionExerciseId;
    private Long exerciseId; // Added for exercise detail lookup
    
    // Exercise info
    private String exerciseName;
    private String exerciseType;
    
    // Actual performance
    private Integer sets;
    private Integer reps;
    private BigDecimal weightKg;
    private Integer durationMinutes;
    private BigDecimal distanceKm;
    private Integer caloriesBurned;
    
    // Metadata
    private String notes;
    private LocalDateTime loggedAt;
    private String logType; // "AS_PLANNED" or "MANUAL"
}
