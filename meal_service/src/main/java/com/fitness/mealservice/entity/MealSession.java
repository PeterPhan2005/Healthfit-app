package com.fitness.mealservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * MealSession - Individual day's meal plan in a 4-week plan
 * Similar to WorkoutSession in fitness-service
 */
@Entity
@Table(name = "meal_sessions", indexes = {
    @Index(name = "idx_meal_plan", columnList = "meal_plan_id"),
    @Index(name = "idx_session_date", columnList = "session_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID sessionId;
    
    @Column(name = "meal_plan_id", nullable = false)
    private java.util.UUID mealPlanId;
    
    @Column(name = "week_number")
    @Builder.Default
    private Integer weekNumber = 1; // Week 1-4 in the program
    
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", length = 20)
    private DayOfWeek dayOfWeek;
    
    @Column(name = "session_date")
    private LocalDate sessionDate; // Specific date for this meal session
    
    @Column(name = "is_workout_day")
    @Builder.Default
    private Boolean isWorkoutDay = false;
    
    @Column(name = "tdee")
    private Double tdee; // User's TDEE (adjusted for goal)
    
    @Column(name = "calories_burned")
    private Double caloriesBurned; // From workout plan for this day
    
    @Column(name = "target_calories")
    private Double targetCalories; // tdee + caloriesBurned
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum DayOfWeek {
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
    }
}
