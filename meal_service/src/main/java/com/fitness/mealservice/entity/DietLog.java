package com.fitness.mealservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DietLog - Log of consumed meals
 * Similar to WorkoutLog in fitness-service
 * Links to SessionMeal for plan tracking
 */
@Entity
@Table(name = "diet_logs", indexes = {
    @Index(name = "idx_user_date", columnList = "user_id, date"),
    @Index(name = "idx_session_meal", columnList = "session_meal_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DietLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID logId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "date", nullable = false)
    private LocalDate date;
    
    // Link to SessionMeal (if this log is from a plan)
    @Column(name = "session_meal_id")
    private UUID sessionMealId;
    
    @ManyToOne
    @JoinColumn(name = "meal_id")
    @JsonIgnore
    private Meal meal;
    
    @Column(name = "meal_name")
    private String mealName; // Save name to avoid data loss if meal is deleted
    
    @Column(name = "quantity")
    private Double quantity;
    
    @Column(name = "total_calories")
    private Double totalCalories;
    
    @Column(name = "total_protein")
    private Double totalProtein;
    
    @Column(name = "total_carbs")
    private Double totalCarbs;
    
    @Column(name = "total_fat")
    private Double totalFat;
    
    @Column(name = "total_fiber")
    private Double totalFiber;
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
