package com.fitness.mealservice.client;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class WorkoutServiceClient {
    
    private final RestTemplate restTemplate;
    private final String workoutServiceUrl;
    
    public WorkoutServiceClient(RestTemplate restTemplate,
                               @Value("${services.workout-service.url:http://localhost:8083}") String workoutServiceUrl) {
        this.restTemplate = restTemplate;
        this.workoutServiceUrl = workoutServiceUrl;
    }
    
    /**
     * Get calories burned for a specific date from user's active workout plan
     */
    public WorkoutDayInfo getWorkoutDayInfo(String userId, LocalDate date) {
        try {
            String url = workoutServiceUrl + "/api/v1/workout/plan/active/day?date=" + date.toString();
            
            // Add Authorization header if needed
            Map<String, String> headers = new HashMap<>();
            headers.put("X-User-Id", userId);
            
            WorkoutSessionResponse response = restTemplate.getForObject(url, WorkoutSessionResponse.class);
            
            if (response != null && response.getSession() != null) {
                WorkoutDayInfo info = new WorkoutDayInfo();
                info.setHasWorkout(true);
                info.setCaloriesBurned(response.getSession().getTotalCaloriesBurned());
                info.setSessionDate(date);
                return info;
            }
        } catch (Exception e) {
            // No workout or service unavailable
        }
        
        return getRestDayInfo(date);
    }
    
    private WorkoutDayInfo getRestDayInfo(LocalDate date) {
        WorkoutDayInfo info = new WorkoutDayInfo();
        info.setHasWorkout(false);
        info.setCaloriesBurned(0.0);
        info.setSessionDate(date);
        return info;
    }
    
    @Data
    public static class WorkoutDayInfo {
        private LocalDate sessionDate;
        private Boolean hasWorkout;
        private Double caloriesBurned;
    }
    
    @Data
    private static class WorkoutSessionResponse {
        private WorkoutSession session;
    }
    
    @Data
    private static class WorkoutSession {
        private String sessionId;
        private LocalDate sessionDate;
        private Double totalCaloriesBurned;
        private Boolean isRestDay;
    }
}
