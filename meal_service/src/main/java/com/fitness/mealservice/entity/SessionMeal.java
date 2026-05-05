package com.fitness.mealservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * SessionMeal - Individual meal in a meal session (breakfast, lunch, dinner, snack)
 * Similar to SessionExercise in fitness-service
 */
@Entity
@Table(name = "session_meals", indexes = {
    @Index(name = "idx_session", columnList = "meal_session_id"),
    @Index(name = "idx_meal", columnList = "meal_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionMeal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;
    
    @Column(name = "meal_session_id", nullable = false)
    private java.util.UUID mealSessionId;
    
    @Column(name = "meal_id", nullable = false)
    private java.util.UUID mealId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", length = 20)
    private MealType mealType; // BREAKFAST, LUNCH, DINNER, SNACK
    
    @Column(name = "meal_order")
    private Integer mealOrder; // 1=breakfast, 2=lunch, 3=dinner, 4=snack
    
    // Planned quantity
    @Column(name = "planned_quantity")
    @Builder.Default
    private Double plannedQuantity = 1.0; // Default 1 serving
    
    // Nutritional values (pre-calculated for this serving)
    @Column(name = "planned_calories")
    private Double plannedCalories;
    
    @Column(name = "planned_protein")
    private Double plannedProtein;
    
    @Column(name = "planned_carbs")
    private Double plannedCarbs;
    
    @Column(name = "planned_fat")
    private Double plannedFat;
    
    @Column(name = "planned_fiber")
    private Double plannedFiber;
    
    // Completion tracking (similar to SessionExercise)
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
    
    // Enum for meal type
    public enum MealType {
        BREAKFAST, LUNCH, DINNER, SNACK
    }
    
    // Enum for completion status (same as SessionExercise)
    public enum CompletionStatus {
        PENDING,    // Not consumed yet
        COMPLETED,  // Consumed
        SKIPPED     // Skipped this meal
    }
}
