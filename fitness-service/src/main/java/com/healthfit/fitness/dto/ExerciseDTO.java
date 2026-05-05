package com.healthfit.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseDTO {
    private Long id;
    private String name;
    private String description;
    private String exerciseType; // COMPOUND, ISOLATION, CARDIO, FLEXIBILITY, PLYOMETRIC
    private String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED
    private String primaryMuscleGroup; // CHEST, BACK, LEGS, SHOULDERS, ARMS, ABS, GLUTES, FULL_BODY, CARDIO
    private String requiredEquipment; // JSON string: ["BARBELL", "BENCH"]
    private String imageUrl;
    private String videoUrl;
}
