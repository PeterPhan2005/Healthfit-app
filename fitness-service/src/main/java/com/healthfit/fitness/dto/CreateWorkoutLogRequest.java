package com.healthfit.fitness.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Request DTO for creating workout log (manual entry)
 */
@Data
public class CreateWorkoutLogRequest {
    
    @NotNull(message = "Session exercise ID is required")
    private Long sessionExerciseId;
    
    // For STRENGTH exercises
    private Integer sets;
    private Integer reps;
    private BigDecimal weightKg;
    
    // For CARDIO exercises
    private Integer durationMinutes;
    private BigDecimal distanceKm;
    
    // Optional notes
    private String notes;
}
