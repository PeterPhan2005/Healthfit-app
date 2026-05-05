package com.healthfit.fitness.repository;

import com.healthfit.fitness.entity.WorkoutSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    
    List<WorkoutSession> findByWorkoutPlanIdOrderByWeekNumberAscSessionOrderAsc(Long workoutPlanId);
    
    List<WorkoutSession> findByWorkoutPlanIdAndWeekNumberOrderBySessionOrderAsc(Long workoutPlanId, Integer weekNumber);
}
