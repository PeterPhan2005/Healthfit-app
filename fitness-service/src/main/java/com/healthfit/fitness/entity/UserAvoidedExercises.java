package com.healthfit.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * UserAvoidedExercises - Computed list of exercises user should avoid
 * 
 * Purpose: Cache unsuitable exercises based on user conditions
 * 
 * This is computed from request parameters (not stored user profile):
 * - Missing equipment
 * - Too difficult for experience level
 * - Injury conflicts
 * 
 * Benefits:
 * - ONE record per user
 * - Fast lookup during plan generation
 * - Updated when user generates new plan with different conditions
 * 
 * Example avoidedExerciseIds: [1, 3, 5, 8, 10, 15, 20, 25]
 */
@Entity
@Table(name = "user_avoided_exercises", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAvoidedExercises {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false, unique = true, length = 36)
    private String userId; // UUID from Auth Service
    
    /**
     * JSON array of exercise IDs to avoid
     * Format: [1, 3, 5, 8, 10, 15, 20, 25]
     */
    @Column(name = "avoided_exercise_ids", columnDefinition = "TEXT")
    private String avoidedExerciseIds;
    
    /**
     * Total count of avoided exercises
     */
    @Column(name = "total_avoided_count")
    private Integer totalAvoidedCount;
    
    /**
     * Last time this was computed
     */
    @Column(name = "computed_at", nullable = false)
    private LocalDateTime computedAt;
    
    /**
     * Conditions used for computation (for reference)
     * JSON format with experienceLevel, equipmentAvailable, injuredBodyParts
     */
    @Column(name = "computation_conditions", columnDefinition = "TEXT")
    private String computationConditions;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        computedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        computedAt = LocalDateTime.now();
    }
}
