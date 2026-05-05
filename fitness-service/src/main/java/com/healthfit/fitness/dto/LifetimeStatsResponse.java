package com.healthfit.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for lifetime workout statistics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LifetimeStatsResponse {
    
    /**
     * Current workout streak (consecutive days with workouts)
     */
    private Integer currentStreak;
    
    /**
     * Total number of workouts completed
     */
    private Long totalWorkouts;
    
    /**
     * Total volume lifted (sum of sets × reps × weight)
     */
    private Long totalVolume;
    
    /**
     * Total calories burned across all workouts
     */
    private Long totalCalories;
    
    /**
     * Average workouts per week (last 12 weeks)
     */
    private Double weeklyAverage;
}
