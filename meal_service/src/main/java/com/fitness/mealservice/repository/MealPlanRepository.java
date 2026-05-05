package com.fitness.mealservice.repository;

import com.fitness.mealservice.entity.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MealPlanRepository extends JpaRepository<MealPlan, UUID> {
    
    Optional<MealPlan> findByUserIdAndIsActiveTrue(String userId);
    
    List<MealPlan> findByUserIdOrderByCreatedAtDesc(String userId);
    
    @Modifying
    @Query("UPDATE MealPlan mp SET mp.isActive = false WHERE mp.userId = :userId AND mp.isActive = true")
    void deactivateAllForUser(String userId);
}
