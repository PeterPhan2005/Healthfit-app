package com.healthfit.fitness.repository;

import com.healthfit.fitness.entity.WorkoutLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {
    
    /**
     * Get log for a specific session exercise (1:1 relationship)
     */
    Optional<WorkoutLog> findBySessionExerciseId(Long sessionExerciseId);
    
    /**
     * Check if log exists for a session exercise
     */
    boolean existsBySessionExerciseId(Long sessionExerciseId);
    
    /**
     * Get logs within a date range (for progress tracking)
     */
    @Query("SELECT wl FROM WorkoutLog wl WHERE wl.loggedAt BETWEEN :startDate AND :endDate ORDER BY wl.loggedAt ASC")
    List<WorkoutLog> findByLoggedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    /**
     * Get logs for multiple session exercises (for a workout session)
     */
    List<WorkoutLog> findBySessionExerciseIdIn(List<Long> sessionExerciseIds);
    
    /**
     * Delete log for a session exercise
     */
    void deleteBySessionExerciseId(Long sessionExerciseId);
    
    /**
     * Get aggregated workout statistics by date range (for charts)
     * Returns daily totals: date, totalCaloriesBurned, totalDuration, workoutCount
     */
    @Query("SELECT DATE(wl.loggedAt) as date, " +
           "SUM(wl.caloriesBurned) as totalCaloriesBurned, " +
           "SUM(wl.durationMinutes) as totalDuration, " +
           "COUNT(wl.id) as workoutCount " +
           "FROM WorkoutLog wl " +
           "WHERE DATE(wl.loggedAt) BETWEEN :fromDate AND :toDate " +
           "GROUP BY DATE(wl.loggedAt) " +
           "ORDER BY DATE(wl.loggedAt) ASC")
    List<Object[]> findWorkoutStatsByDateRange(@Param("fromDate") java.time.LocalDate fromDate, 
                                                @Param("toDate") java.time.LocalDate toDate);
    
    /**
     * Get all workout logs for a specific user (via session exercise join)
     * Used for lifetime stats calculation
     */
    @Query("SELECT wl FROM WorkoutLog wl " +
           "JOIN SessionExercise se ON wl.sessionExerciseId = se.id " +
           "JOIN WorkoutSession ws ON se.workoutSessionId = ws.id " +
           "JOIN WorkoutPlan wp ON ws.workoutPlanId = wp.id " +
           "WHERE wp.userId = :userId " +
           "AND wl.loggedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY wl.loggedAt ASC")
    List<WorkoutLog> findByUserIdAndLoggedAtBetween(@Param("userId") String userId,
                                                     @Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);
    
    /**
     * Get daily aggregated stats for a specific user
     * Used for charts
     */
    @Query("SELECT CAST(wl.loggedAt AS LocalDate) as date, " +
           "SUM(wl.caloriesBurned) as totalCaloriesBurned, " +
           "SUM(wl.durationMinutes) as totalDuration, " +
           "COUNT(wl.id) as workoutCount " +
           "FROM WorkoutLog wl " +
           "JOIN SessionExercise se ON wl.sessionExerciseId = se.id " +
           "JOIN WorkoutSession ws ON se.workoutSessionId = ws.id " +
           "JOIN WorkoutPlan wp ON ws.workoutPlanId = wp.id " +
           "WHERE wp.userId = :userId " +
           "AND wl.loggedAt >= :fromDateTime " +
           "AND wl.loggedAt < :toDateTime " +
           "GROUP BY CAST(wl.loggedAt AS LocalDate) " +
           "ORDER BY CAST(wl.loggedAt AS LocalDate) ASC")
    List<Object[]> findDailyStatsByUserIdAndDateRange(@Param("userId") String userId,
                                                       @Param("fromDateTime") LocalDateTime fromDateTime,
                                                       @Param("toDateTime") LocalDateTime toDateTime);
}

