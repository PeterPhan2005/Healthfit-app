package com.fitness.mealservice.repository;

import com.fitness.mealservice.entity.DietLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface DietLogRepository extends JpaRepository<DietLog, UUID> {
    
    List<DietLog> findByUserIdAndDate(String userId, LocalDate date);
    
    List<DietLog> findByUserIdAndDateBetween(String userId, LocalDate startDate, LocalDate endDate);
    
    List<DietLog> findByUserId(String userId);
    
    // Check if session meal already logged (1:1 relationship like WorkoutLog)
    boolean existsBySessionMealId(UUID sessionMealId);
}
