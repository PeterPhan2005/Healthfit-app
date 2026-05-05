package com.fitness.mealservice.repository;

import com.fitness.mealservice.entity.SessionMeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SessionMealRepository extends JpaRepository<SessionMeal, UUID> {
    
    List<SessionMeal> findByMealSessionIdOrderByMealOrderAsc(UUID mealSessionId);
    
    Optional<SessionMeal> findByMealSessionIdAndMealType(UUID mealSessionId, SessionMeal.MealType mealType);
    
    void deleteByMealSessionId(UUID mealSessionId);
}
