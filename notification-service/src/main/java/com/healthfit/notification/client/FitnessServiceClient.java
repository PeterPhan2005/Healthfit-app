package com.healthfit.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Map;

/**
 * Feign Client for Fitness Service
 * Used to get workout session by date
 */
@FeignClient(
    name = "fitness-service",
    url = "${service.fitness.url}"
)
public interface FitnessServiceClient {

    /**
     * Get workout session by date (internal endpoint)
     * @param userId User ID
     * @param date Date in format yyyy-MM-dd
     * @return Workout session with exercises
     */
    @GetMapping("/api/fitness/plans/internal/session-by-date/{userId}")
    Map<String, Object> getWorkoutSessionByDate(
        @PathVariable("userId") String userId,
        @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    );
}
