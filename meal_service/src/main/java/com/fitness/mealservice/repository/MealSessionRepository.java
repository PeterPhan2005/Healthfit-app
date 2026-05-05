package com.fitness.mealservice.repository;

import com.fitness.mealservice.entity.MealSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MealSessionRepository extends JpaRepository<MealSession, UUID> {
    
    List<MealSession> findByMealPlanIdOrderBySessionDateAsc(UUID mealPlanId);
    
    Optional<MealSession> findByMealPlanIdAndSessionDate(UUID mealPlanId, LocalDate sessionDate);
    
    void deleteByMealPlanId(UUID mealPlanId);
}
