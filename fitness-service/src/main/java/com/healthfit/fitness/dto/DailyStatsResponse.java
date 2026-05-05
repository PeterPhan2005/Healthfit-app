package com.healthfit.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Response DTO for daily workout statistics (for charts)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyStatsResponse {
    
    /**
     * Date of the workout
     */
    private LocalDate date;
    
    /**
     * Total calories burned on this date
     */
    private Integer caloriesBurned;
    
    /**
     * Total duration in minutes on this date
     */
    private Integer durationMinutes;
    
    /**
     * Number of workouts completed on this date
     */
    private Long workoutCount;
}
