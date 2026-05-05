package com.healthfit.fitness.service;

import com.healthfit.fitness.dto.DailyStatsResponse;
import com.healthfit.fitness.dto.LifetimeStatsResponse;
import com.healthfit.fitness.entity.WorkoutLog;
import com.healthfit.fitness.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for calculating workout statistics
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WorkoutStatsService {
    
    private final WorkoutLogRepository workoutLogRepository;
    
    /**
     * Get lifetime workout statistics for a user
     * All calculations are based on workout logs from the beginning
     */
    public LifetimeStatsResponse getLifetimeStats(String userId) {
        log.info("Calculating lifetime stats for user: {}", userId);
        
        // Get all workout logs for this user (from beginning of time)
        LocalDateTime beginningOfTime = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime now = LocalDateTime.now();
        List<WorkoutLog> allLogs = workoutLogRepository.findByUserIdAndLoggedAtBetween(userId, beginningOfTime, now);
        
        if (allLogs.isEmpty()) {
            return LifetimeStatsResponse.builder()
                .currentStreak(0)
                .totalWorkouts(0L)
                .totalVolume(0L)
                .totalCalories(0L)
                .weeklyAverage(0.0)
                .build();
        }
        
        // 1. Calculate current streak (consecutive days with workouts)
        Integer currentStreak = calculateStreak(allLogs);
        
        // 2. Total workouts
        Long totalWorkouts = (long) allLogs.size();
        
        // 3. Total volume (sets × reps × weight)
        Long totalVolume = allLogs.stream()
            .mapToLong(log -> {
                if (log.getSets() != null && log.getReps() != null && log.getWeightKg() != null) {
                    return (long) log.getSets() * log.getReps() * log.getWeightKg().longValue();
                }
                return 0L;
            })
            .sum();
        
        // 4. Total calories
        Long totalCalories = allLogs.stream()
            .mapToLong(log -> log.getCaloriesBurned() != null ? log.getCaloriesBurned() : 0)
            .sum();
        
        // 5. Weekly average (last 12 weeks)
        LocalDateTime twelveWeeksAgo = LocalDateTime.now().minusWeeks(12);
        long recentWorkoutsCount = allLogs.stream()
            .filter(log -> log.getLoggedAt().isAfter(twelveWeeksAgo))
            .count();
        Double weeklyAverage = recentWorkoutsCount / 12.0;
        
        log.info("Lifetime stats calculated - Streak: {}, Workouts: {}, Volume: {}, Calories: {}, Avg: {}", 
                currentStreak, totalWorkouts, totalVolume, totalCalories, weeklyAverage);
        
        return LifetimeStatsResponse.builder()
            .currentStreak(currentStreak)
            .totalWorkouts(totalWorkouts)
            .totalVolume(totalVolume)
            .totalCalories(totalCalories)
            .weeklyAverage(Math.round(weeklyAverage * 10.0) / 10.0) // Round to 1 decimal
            .build();
    }
    
    /**
     * Get daily workout statistics for date range (for charts)
     */
    public List<DailyStatsResponse> getDailyStats(String userId, LocalDate from, LocalDate to) {
        log.info("Getting daily stats for user {} from {} to {}", userId, from, to);
        
        // Convert LocalDate to LocalDateTime for query
        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.plusDays(1).atStartOfDay(); // Exclusive end
        
        List<Object[]> rawStats = workoutLogRepository.findDailyStatsByUserIdAndDateRange(userId, fromDateTime, toDateTime);
        
        return rawStats.stream().map(stat -> {
            LocalDate date = (LocalDate) stat[0];
            Integer caloriesBurned = stat[1] != null ? ((Number) stat[1]).intValue() : 0;
            Integer durationMinutes = stat[2] != null ? ((Number) stat[2]).intValue() : 0;
            Long workoutCount = stat[3] != null ? ((Number) stat[3]).longValue() : 0L;
            
            return DailyStatsResponse.builder()
                .date(date)
                .caloriesBurned(caloriesBurned)
                .durationMinutes(durationMinutes)
                .workoutCount(workoutCount)
                .build();
        }).collect(Collectors.toList());
    }
    
    /**
     * Calculate current workout streak (consecutive days)
     * Algorithm:
     * 1. Extract unique workout dates from logs
     * 2. Sort dates in descending order (most recent first)
     * 3. Start from today and count backwards
     * 4. If gap > 1 day, streak ends
     */
    private Integer calculateStreak(List<WorkoutLog> logs) {
        // Extract unique dates
        Set<LocalDate> workoutDates = logs.stream()
            .map(log -> log.getLoggedAt().toLocalDate())
            .collect(Collectors.toSet());
        
        if (workoutDates.isEmpty()) {
            return 0;
        }
        
        // Sort in descending order
        List<LocalDate> sortedDates = workoutDates.stream()
            .sorted((d1, d2) -> d2.compareTo(d1)) // Descending
            .collect(Collectors.toList());
        
        LocalDate today = LocalDate.now();
        LocalDate checkDate = today;
        int streak = 0;
        
        // Check if there's a workout today or yesterday (grace period)
        if (!sortedDates.contains(today) && !sortedDates.contains(today.minusDays(1))) {
            return 0; // No recent workout, streak is 0
        }
        
        // If no workout today, start from yesterday
        if (!sortedDates.contains(today)) {
            checkDate = today.minusDays(1);
        }
        
        // Count consecutive days
        for (LocalDate date : sortedDates) {
            if (date.equals(checkDate)) {
                streak++;
                checkDate = checkDate.minusDays(1);
            } else if (date.isBefore(checkDate)) {
                // Gap found, streak ends
                break;
            }
        }
        
        return streak;
    }
}
