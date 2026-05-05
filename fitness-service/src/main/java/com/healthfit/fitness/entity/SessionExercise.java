package com.healthfit.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * SessionExercise - Exercise in a workout session
 */
@Entity
@Table(name = "session_exercises", indexes = {
    @Index(name = "idx_session", columnList = "workout_session_id"),
    @Index(name = "idx_exercise", columnList = "exercise_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionExercise {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "session_exercise_seq")
    @SequenceGenerator(name = "session_exercise_seq", sequenceName = "session_exercises_id_seq", allocationSize = 1)
    private Long id;
    
    @Column(name = "workout_session_id", nullable = false)
    private Long workoutSessionId;
    
    @Column(name = "exercise_id", nullable = false)
    private Long exerciseId;
    
    @Column(name = "exercise_order")
    private Integer exerciseOrder; // Order in the session: 1, 2, 3...
    
    // Prescription for STRENGTH exercises
    @Column(name = "sets")
    private Integer sets;
    
    @Column(name = "reps")
    private Integer reps; // Target reps
    
    @Column(name = "weight_kg", precision = 5, scale = 2)
    private java.math.BigDecimal weightKg; // Weight for this session (NULL for cardio/bodyweight)
    
    @Column(name = "rest_seconds")
    private Integer restSeconds;
    
    // Prescription for CARDIO exercises
    @Column(name = "duration_minutes")
    private Integer durationMinutes; // For running, cycling, etc.
    
    @Column(name = "distance_km", precision = 5, scale = 2)
    private java.math.BigDecimal distanceKm; // For running, cycling
    
    @Column(name = "target_pace")
    private String targetPace; // "5:30 min/km", "moderate intensity"
    
    // Calories burned for this exercise
    @Column(name = "calories_burned")
    private Integer caloriesBurned;
    
    // Completion tracking
    @Enumerated(EnumType.STRING)
    @Column(name = "completion_status", length = 20)
    @Builder.Default
    private CompletionStatus completionStatus = CompletionStatus.PENDING;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Enum for completion status
    public enum CompletionStatus {
        PENDING,    // Chưa tập
        COMPLETED,  // Đã hoàn thành
        FAILED      // Không hoàn thành được
    }
}
