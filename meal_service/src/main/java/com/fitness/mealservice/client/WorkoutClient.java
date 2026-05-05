package com.fitness.mealservice.client;

import com.fitness.mealservice.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "workout-service", url = "http://localhost:8083/api/v1/workouts")
public interface WorkoutClient {
    @GetMapping("/internal/today-status/{userId}")
    ApiResponse getTodayStatus(@PathVariable("userId") String userId);
    
    @GetMapping("/internal/status-by-date/{userId}/{date}")
    ApiResponse getStatusByDate(@PathVariable("userId") String userId, @PathVariable("date") java.time.LocalDate date);
}
