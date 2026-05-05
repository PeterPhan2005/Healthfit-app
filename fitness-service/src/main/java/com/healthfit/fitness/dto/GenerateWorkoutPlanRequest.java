package com.healthfit.fitness.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Request DTO for generating workout plan
 * All filter conditions are provided by frontend
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerateWorkoutPlanRequest {
    
    // ============================================================
    // A. GOALS
    // ============================================================
    // ✅ CHANGED: Optional - Can be null (will use default or from User Service)
    private String goalType; // LOSING_WEIGHT, GAIN_MUSCLE, MAINTENANCE, STRENGTH, BODY_RECOMP
    
    // focusMuscleGroups removed - Skeleton decides muscle groups based on level + goal
    
    // ============================================================
    // B. AVAILABILITY (Removed - Skeleton decides based on level)
    // ============================================================
    // workoutDaysPerWeek is now determined by skeleton:
    // - BEGINNER: 3 days/week
    // - INTERMEDIATE: 4-5 days/week
    // - ADVANCED: 5-6 days/week
    
    // ============================================================
    // C. EQUIPMENT
    // ============================================================
    // ✅ CHANGED: Optional - Will be filled from User Service if not provided
    private List<String> equipmentAvailable; // ["ALL"], ["DUMBBELL", "BARBELL"], or [] for no equipment (bodyweight only)
    
    // ============================================================
    // D. LEVEL & CONDITION
    // ============================================================
    // ✅ CHANGED: Optional - Will be filled from User Service if not provided
    private String experienceLevel; // BEGINNER, INTERMEDIATE, ADVANCED
    
    // ✅ CHANGED: Optional - Will be filled from User Service if not provided
    private List<String> injuredBodyParts; // Optional: LOWER_BACK, KNEE, SHOULDER, etc.
}
