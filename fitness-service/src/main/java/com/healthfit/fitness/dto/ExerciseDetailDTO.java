package com.healthfit.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseDetailDTO {
    private Long id;
    private String name;
    private String description;
    private String exerciseType; // COMPOUND, ISOLATION, CARDIO, FLEXIBILITY, PLYOMETRIC
    private String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED
    private String primaryMuscleGroup; // CHEST, BACK, LEGS, SHOULDERS, ARMS, ABS, GLUTES, FULL_BODY, CARDIO
    private String requiredEquipment; // JSON string: ["BARBELL", "BENCH"]
    private String avoidIfInjured; // JSON string: ["LOWER_BACK", "KNEE"]
    private String videoUrl;
    private String imageUrl;
    
    // Recommendations for STRENGTH exercises
    private Integer recommendedSets;
    private Integer recommendedRepsMin;
    private Integer recommendedRepsMax;
    private Integer restSeconds;
    private BigDecimal caloriesPerRep;
    
    // Recommendations for CARDIO exercises
    private Integer recommendedDurationMinutes;
    private BigDecimal recommendedDistanceKm;
    private String recommendedPace;
    private BigDecimal caloriesPerMinute;
}
