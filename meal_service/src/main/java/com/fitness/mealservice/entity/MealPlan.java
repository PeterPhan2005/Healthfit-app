package com.fitness.mealservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * MealPlan - Generated 4-week meal plan for user
 * Similar to WorkoutPlan in fitness-service
 */
@Entity
@Table(name = "meal_plans", indexes = {
    @Index(name = "idx_user_active", columnList = "user_id, is_active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID planId;
    
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;
    
    @Column(name = "weeks_duration")
    @Builder.Default
    private Integer weeksDuration = 4; // Default 4-week program
    
    @Column(name = "start_date")
    private LocalDate startDate;
    
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
