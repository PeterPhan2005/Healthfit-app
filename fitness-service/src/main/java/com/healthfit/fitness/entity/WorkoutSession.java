package com.healthfit.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * WorkoutSession - Individual workout session in a plan
 */
@Entity
@Table(name = "workout_sessions", indexes = {
    @Index(name = "idx_plan", columnList = "workout_plan_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "workout_session_seq")
    @SequenceGenerator(name = "workout_session_seq", sequenceName = "workout_sessions_id_seq", allocationSize = 1)
    private Long id;
    
    @Column(name = "workout_plan_id", nullable = false)
    private Long workoutPlanId;
    
    @Column(name = "week_number")
    @Builder.Default
    private Integer weekNumber = 1; // Week 1-4 in the program
    
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", length = 20)
    private DayOfWeek dayOfWeek;
    
    @Column(name = "session_date")
    private LocalDate sessionDate; // Ngày cụ thể để tập session này
    
    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDurationMinutes;
    
    @Column(name = "session_order")
    private Integer sessionOrder; // 1, 2, 3, 4 in the week
    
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
