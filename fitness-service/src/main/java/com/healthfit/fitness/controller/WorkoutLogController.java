package com.healthfit.fitness.controller;

import com.healthfit.common.dto.ApiResponse;
import com.healthfit.fitness.dto.CreateWorkoutLogRequest;
import com.healthfit.fitness.dto.WorkoutLogResponse;
import com.healthfit.fitness.service.WorkoutLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for workout logging
 */
@RestController
@RequestMapping("/api/fitness/logs")
@RequiredArgsConstructor
@Slf4j
public class WorkoutLogController {
    
    private final WorkoutLogService workoutLogService;
    
    /**
     * API 1: Create workout log with manual entry
     * POST /api/fitness/logs
     * 
     * User nhập sets, reps, weight, duration
     * System tính calories burned
     */
    @PostMapping
    public ResponseEntity<ApiResponse<WorkoutLogResponse>> createWorkoutLog(
            @Valid @RequestBody CreateWorkoutLogRequest request
    ) {
        log.info("POST /api/fitness/logs - Session Exercise ID: {}", request.getSessionExerciseId());
        
        WorkoutLogResponse response = workoutLogService.createWorkoutLog(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Workout logged successfully", response));
    }
    
    /**
     * API 2: Complete workout as planned (100%)
     * POST /api/fitness/logs/complete-as-planned/{sessionExerciseId}
     * 
     * Copy data from SessionExercise to WorkoutLog
     * System tính calories burned
     */
    @PostMapping("/complete-as-planned/{sessionExerciseId}")
    public ResponseEntity<ApiResponse<WorkoutLogResponse>> completeAsPlanned(
            @PathVariable Long sessionExerciseId
    ) {
        log.info("POST /api/fitness/logs/complete-as-planned/{}", sessionExerciseId);
        
        WorkoutLogResponse response = workoutLogService.completeAsPlanned(sessionExerciseId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Workout completed as planned", response));
    }
    
    /**
     * API 3: Get workout logs by date range with pagination
     * GET /api/fitness/logs?startDate=2024-12-01&endDate=2024-12-31&page=0&size=10
     * GET /api/fitness/logs?page=0&size=10 (all logs)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getWorkoutLogsByDateRange(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            jakarta.servlet.http.HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/logs - User: {}, Date range: {} to {}, Page: {}, Size: {}", 
                userId, startDate, endDate, page, size);
        
        java.util.Map<String, Object> result = workoutLogService.getWorkoutLogsByDateRangeWithPagination(
                userId, startDate, endDate, page, size);
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout logs retrieved successfully", result)
        );
    }
    
    /**
     * Get current authenticated user's ID from request attribute
     */
    private String getCurrentUserId(jakarta.servlet.http.HttpServletRequest request) {
        org.springframework.security.core.Authentication authentication = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new com.healthfit.common.exception.UnauthorizedException("User not authenticated");
        }
        
        String userId = (String) request.getAttribute("userId");
        
        if (userId == null) {
            log.error("User ID not found in request attributes");
            throw new com.healthfit.common.exception.UnauthorizedException("Invalid user ID in token");
        }
        
        return userId;
    }
    
    /**
     * API 4: Get workout statistics by date range (for charts)
     * GET /api/fitness/logs/stats/range?from=2024-12-01&to=2024-12-31
     * 
     * Returns daily aggregated data: date, totalCaloriesBurned, totalDuration, workoutCount
     */
    @GetMapping("/stats/range")
    public ResponseEntity<ApiResponse<List<java.util.Map<String, Object>>>> getWorkoutStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate to
    ) {
        log.info("GET /api/fitness/logs/stats/range - Date range: {} to {}", from, to);
        
        List<java.util.Map<String, Object>> stats = workoutLogService.getWorkoutStats(from, to);
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout statistics retrieved successfully", stats)
        );
    }
}
