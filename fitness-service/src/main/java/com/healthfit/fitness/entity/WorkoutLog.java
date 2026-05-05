package com.healthfit.fitness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * WorkoutLog - Ghi lại thực tế user đã tập như thế nào
 * 
 * Relationship: SessionExercise (PLAN) 1:1 WorkoutLog (ACTUAL)
 * 
 * Use cases:
 * - User hoàn thành bài tập → Tạo 1 WorkoutLog
 * - So sánh plan vs actual để tracking progress
 * - Tính total volume (sets x reps x weight)
 */
@Entity
@Table(name = "workout_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * FK to SessionExercise (PLAN)
     * Relationship: 1:1 (One SessionExercise has One WorkoutLog)
     */
    @Column(name = "session_exercise_id", nullable = false, unique = true)
    private Long sessionExerciseId;
    
    // ============================================================
    // STRENGTH EXERCISE FIELDS
    // ============================================================
    
    /**
     * Actual sets completed
     */
    @Column(name = "sets")
    private Integer sets;
    
    /**
     * Actual reps completed (có thể khác với target)
     */
    @Column(name = "reps")
    private Integer reps;
    
    /**
     * Actual weight used (có thể khác với target)
     */
    @Column(name = "weight_kg", precision = 5, scale = 2)
    private BigDecimal weightKg;
    
    // ============================================================
    // CARDIO EXERCISE FIELDS
    // ============================================================
    
    /**
     * Actual duration (for cardio)
     */
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    /**
     * Actual distance (for running, cycling)
     */
    @Column(name = "distance_km", precision = 5, scale = 2)
    private BigDecimal distanceKm;
    
    // ============================================================
    // COMMON FIELDS
    // ============================================================
    
    /**
     * Actual calories burned (calculated by system)
     */
    @Column(name = "calories_burned")
    private Integer caloriesBurned;
    
    /**
     * User's notes for this exercise
     */
    @Column(name = "notes", length = 500)
    private String notes;
    
    /**
     * Timestamp when this exercise was logged
     */
    @Column(name = "logged_at", nullable = false, updatable = false)
    private LocalDateTime loggedAt;
    
    @PrePersist
    protected void onCreate() {
        if (loggedAt == null) {
            loggedAt = LocalDateTime.now();
        }
    }
}
