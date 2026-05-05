package com.healthfit.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * WorkoutPlan - Generated workout plan for user
 */
@Entity
@Table(name = "workout_plans", indexes = {
    @Index(name = "idx_user_active", columnList = "user_id, is_active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "workout_plan_seq")
    @SequenceGenerator(name = "workout_plan_seq", sequenceName = "workout_plans_id_seq", allocationSize = 1)
    private Long id;
    
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId; // UUID from Auth Service
    
    @Column(name = "weeks_duration")
    @Builder.Default
    private Integer weeksDuration = 4; // Default 4-week program
    
    // Goal type
    @Column(name = "goal", length = 50)
    private String goal; // LOSING_WEIGHT, GAIN_MUSCLE, STRENGTH, BODY_RECOMP, MAINTENANCE
    
    // Status
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "start_date")
    private LocalDate startDate;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
