package com.healthfit.fitness.controller;

import com.healthfit.common.dto.ApiResponse;
import com.healthfit.common.exception.UnauthorizedException;
import com.healthfit.fitness.dto.GenerateWorkoutPlanRequest;
import com.healthfit.fitness.dto.WorkoutPlanResponse;
import com.healthfit.fitness.service.WorkoutPlanService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for workout plan generation and management
 */
@RestController
@RequestMapping("/api/fitness/plans")
@RequiredArgsConstructor
@Slf4j
public class WorkoutPlanController {
    
    private final WorkoutPlanService workoutPlanService;
    
    /**
     * Generate new workout plan
     * POST /api/fitness/plans/generate
     * 
     * Process:
     * 1. Fetch user profile from User Service
     * 2. Auto-fill experienceLevel, equipment, injuries from user profile
     * 3. Filter suitable exercises
     * 4. Generate 4-week workout plan with sessions and exercises
     * 
     * NO REQUEST BODY NEEDED - All data fetched from User Service
     */
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse>> generateWorkoutPlan(
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("POST /api/fitness/plans/generate - User ID: {}", userId);
        
        // Generate workout plan with empty request (data from User Service)
        GenerateWorkoutPlanRequest emptyRequest = GenerateWorkoutPlanRequest.builder().build();
        WorkoutPlanResponse plan = workoutPlanService.generateWorkoutPlan(userId, emptyRequest);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Workout plan generated successfully", plan));
    }
    
    /**
     * Get all workout plans for current user
     * GET /api/fitness/plans
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkoutPlanResponse>>> getMyWorkoutPlans(
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/plans - User ID: {}", userId);
        
        List<WorkoutPlanResponse> plans = workoutPlanService.getUserWorkoutPlans(userId);
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout plans retrieved successfully", plans)
        );
    }
    
    /**
     * Get active workout plan
     * GET /api/fitness/plans/active
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse>> getActiveWorkoutPlan(
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/plans/active - User ID: {}", userId);
        
        WorkoutPlanResponse plan = workoutPlanService.getActiveWorkoutPlan(userId);
        
        if (plan == null) {
            return ResponseEntity.ok(
                    ApiResponse.success("No active workout plan found", null)
            );
        }
        
        return ResponseEntity.ok(
                ApiResponse.success("Active workout plan retrieved successfully", plan)
        );
    }
    
    /**
     * Get workout session by date (Public API - requires JWT)
     * GET /api/fitness/plans/session-by-date?date=2024-12-05
     */
    @GetMapping("/session-by-date")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse.WorkoutSessionResponse>> getWorkoutSessionByDate(
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate date,
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/plans/session-by-date (Public) - User ID: {}, Date: {}", userId, date);
        
        WorkoutPlanResponse.WorkoutSessionResponse session = workoutPlanService.getWorkoutSessionByDate(userId, date);
        
        if (session == null) {
            return ResponseEntity.ok(
                    ApiResponse.success("No workout session found for this date", null)
            );
        }
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout session retrieved successfully", session)
        );
    }
    
    /**
     * Internal API: Get workout session by date for specific user
     * GET /api/fitness/plans/internal/session-by-date/{userId}?date=2024-12-05
     * Used by Notification Service (NO JWT required - internal service-to-service call)
     */
    @GetMapping("/internal/session-by-date/{userId}")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse.WorkoutSessionResponse>> getWorkoutSessionByDateInternal(
            @PathVariable String userId,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate date
    ) {
        log.info("GET /api/fitness/plans/internal/session-by-date/{} (Internal) - Date: {}", userId, date);
        
        WorkoutPlanResponse.WorkoutSessionResponse session = workoutPlanService.getWorkoutSessionByDate(userId, date);
        
        if (session == null) {
            return ResponseEntity.ok(
                    ApiResponse.success("No workout session found for this date", null)
            );
        }
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout session retrieved successfully", session)
        );
    }
    
    /**
     * Get workout plan by ID
     * GET /api/fitness/plans/{planId}
     */
    @GetMapping("/{planId}")
    public ResponseEntity<ApiResponse<WorkoutPlanResponse>> getWorkoutPlan(
            @PathVariable Long planId,
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("GET /api/fitness/plans/{} - User ID: {}", planId, userId);
        
        WorkoutPlanResponse plan = workoutPlanService.getWorkoutPlan(userId, planId);
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout plan retrieved successfully", plan)
        );
    }
    
    /**
     * Set workout plan as active
     * PATCH /api/fitness/plans/{planId}/activate
     */
    @PatchMapping("/{planId}/activate")
    public ResponseEntity<ApiResponse<Void>> activateWorkoutPlan(
            @PathVariable Long planId,
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("PATCH /api/fitness/plans/{}/activate - User ID: {}", planId, userId);
        
        workoutPlanService.activateWorkoutPlan(userId, planId);
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout plan activated successfully", null)
        );
    }
    
    /**
     * Delete workout plan
     * DELETE /api/fitness/plans/{planId}
     */
    @DeleteMapping("/{planId}")
    public ResponseEntity<ApiResponse<Void>> deleteWorkoutPlan(
            @PathVariable Long planId,
            HttpServletRequest request
    ) {
        String userId = getCurrentUserId(request);
        log.info("DELETE /api/fitness/plans/{} - User ID: {}", planId, userId);
        
        workoutPlanService.deleteWorkoutPlan(userId, planId);
        
        return ResponseEntity.ok(
                ApiResponse.success("Workout plan deleted successfully", null)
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
