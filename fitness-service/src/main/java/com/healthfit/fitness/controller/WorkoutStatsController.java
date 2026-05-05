package com.healthfit.fitness.controller;

import com.healthfit.common.dto.ApiResponse;
import com.healthfit.common.exception.UnauthorizedException;
import com.healthfit.fitness.dto.DailyStatsResponse;
import com.healthfit.fitness.dto.LifetimeStatsResponse;
import com.healthfit.fitness.service.WorkoutStatsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for workout statistics
 * Provides lifetime stats and date-range stats for charts
 */
@RestController
@RequestMapping("/api/fitness/stats")
@RequiredArgsConstructor
@Slf4j
public class WorkoutStatsController {
    
    private final WorkoutStatsService workoutStatsService;
    
    /**
     * Get lifetime workout statistics
     * GET /api/fitness/stats/lifetime
     * 
     * Returns:
     * - currentStreak: Consecutive days with workouts
     * - totalWorkouts: Total number of completed workouts
     * - totalVolume: Sum of (sets × reps × weight)
     * - totalCalories: Total calories burned
     * - weeklyAverage: Average workouts per week (last 12 weeks)
     */
    @GetMapping("/lifetime")
    public ResponseEntity<ApiResponse<LifetimeStatsResponse>> getLifetimeStats(
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/stats/lifetime - User ID: {}", userId);
        
        LifetimeStatsResponse stats = workoutStatsService.getLifetimeStats(userId);
        
        return ResponseEntity.ok(
                ApiResponse.success("Lifetime statistics retrieved successfully", stats)
        );
    }
    
    /**
     * Get daily workout statistics by date range (for charts)
     * GET /api/fitness/stats/daily?from=2024-12-01&to=2024-12-31
     * 
     * Returns array of daily stats:
     * - date: Date of workout
     * - caloriesBurned: Total calories on this date
     * - durationMinutes: Total duration on this date
     * - workoutCount: Number of workouts on this date
     */
    @GetMapping("/daily")
    public ResponseEntity<ApiResponse<List<DailyStatsResponse>>> getDailyStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/stats/daily - User ID: {}, From: {}, To: {}", userId, from, to);
        
        List<DailyStatsResponse> stats = workoutStatsService.getDailyStats(userId, from, to);
        
        return ResponseEntity.ok(
                ApiResponse.success("Daily statistics retrieved successfully", stats)
        );
    }
    
    /**
     * Get current authenticated user's ID from request attribute
     */
    private String getCurrentUserId(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        
        String userId = (String) request.getAttribute("userId");
        
        if (userId == null) {
            log.error("User ID not found in request attributes");
            throw new UnauthorizedException("Invalid user ID in token");
        }
        
        return userId;
    }
}
