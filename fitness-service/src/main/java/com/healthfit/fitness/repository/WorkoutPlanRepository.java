package com.healthfit.fitness.repository;

import com.healthfit.fitness.entity.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    
    List<WorkoutPlan> findByUserIdOrderByCreatedAtDesc(String userId);
    
    List<WorkoutPlan> findByUserIdAndIsActiveTrueOrderByCreatedAtDesc(String userId);
    
    Optional<WorkoutPlan> findByUserIdAndIsActiveTrue(String userId);
    
    Optional<WorkoutPlan> findByIdAndUserId(Long id, String userId);
}
