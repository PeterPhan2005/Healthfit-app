package com.healthfit.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Exercise - Master database of all exercises
 */
@Entity
@Table(name = "exercises", indexes = {
    @Index(name = "idx_muscle_group", columnList = "primary_muscle_group"),
    @Index(name = "idx_difficulty", columnList = "difficulty_level")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exercise {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "exercise_seq")
    @SequenceGenerator(name = "exercise_seq", sequenceName = "exercises_id_seq", allocationSize = 1)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(name = "name_normalized", length = 200)
    private String nameNormalized;
    
    // Classification
    @Enumerated(EnumType.STRING)
    @Column(name = "primary_muscle_group", length = 50)
    private MuscleGroup primaryMuscleGroup;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "exercise_type", length = 50)
    private ExerciseType exerciseType;
    
    // Equipment requirements
    @Column(name = "required_equipment", length = 500)
    private String requiredEquipment; // JSON: ["BARBELL", "BENCH"]
    
    // Difficulty
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", length = 20)
    private DifficultyLevel difficultyLevel;
    
    // Safety - SIMPLIFIED
    @Column(name = "avoid_if_injured", length = 200)
    private String avoidIfInjured; // JSON: ["LOWER_BACK", "KNEE"]
    
    // Instructions
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "video_url", length = 500)
    private String videoUrl;
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    // Recommendations for STRENGTH exercises
    @Column(name = "recommended_sets")
    private Integer recommendedSets; // NULL for cardio
    
    @Column(name = "recommended_reps_min")
    private Integer recommendedRepsMin; // NULL for cardio
    
    @Column(name = "recommended_reps_max")
    private Integer recommendedRepsMax; // NULL for cardio
    
    @Column(name = "recommended_weight_kg", precision = 5, scale = 2)
    private BigDecimal recommendedWeightKg; // NULL for cardio/bodyweight
    
    @Column(name = "rest_seconds")
    private Integer restSeconds;
    
    // Recommendations for CARDIO exercises
    @Column(name = "recommended_duration_minutes")
    private Integer recommendedDurationMinutes; // For running, cycling, etc.
    
    @Column(name = "recommended_distance_km", precision = 5, scale = 2)
    private BigDecimal recommendedDistanceKm; // For running, cycling
    
    @Column(name = "recommended_pace")
    private String recommendedPace; // "5:30 min/km", "moderate", "high intensity"
    
    // Metrics
    @Column(name = "calories_per_rep", precision = 4, scale = 2)
    private BigDecimal caloriesPerRep; // For strength exercises
    
    @Column(name = "calories_per_minute", precision = 5, scale = 2)
    private BigDecimal caloriesPerMinute; // For cardio exercises
    
    // Metadata
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (nameNormalized == null && name != null) {
            nameNormalized = name.toLowerCase().trim();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Enums
    public enum MuscleGroup {
        CHEST, BACK, LEGS, SHOULDERS, ARMS, ABS, GLUTES, FULL_BODY, CARDIO
    }
    
    public enum ExerciseType {
        COMPOUND, ISOLATION, CARDIO, FLEXIBILITY, PLYOMETRIC
    }
    
    public enum DifficultyLevel {
        BEGINNER, INTERMEDIATE, ADVANCED
    }
}
