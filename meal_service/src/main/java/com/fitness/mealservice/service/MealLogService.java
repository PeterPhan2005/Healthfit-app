package com.fitness.mealservice.service;

import com.fitness.mealservice.entity.*;
import com.fitness.mealservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * MealLogService - Log consumed meals and update session meal status
 * Similar to WorkoutLogService in fitness-service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MealLogService {
    
    private final DietLogRepository dietLogRepository;
    private final SessionMealRepository sessionMealRepository;
    private final MealRepository mealRepository;
    
    /**
     * Complete meal as planned
     * Copy data from SessionMeal to DietLog and mark as COMPLETED
     */
    @Transactional
    public DietLog completeAsPlanned(UUID sessionMealId, String userId) {
        log.info("Completing meal as planned for session meal: {}", sessionMealId);
        
        // 1. Validate session meal exists
        SessionMeal sessionMeal = sessionMealRepository
            .findById(sessionMealId)
            .orElseThrow(() -> new RuntimeException("Session meal not found"));
        
        // 2. Check if already logged (1:1 relationship)
        if (dietLogRepository.existsBySessionMealId(sessionMealId)) {
            throw new RuntimeException("Meal already logged for this session meal");
        }
        
        // 3. Get meal info
        Meal meal = mealRepository.findById(sessionMeal.getMealId())
            .orElseThrow(() -> new RuntimeException("Meal not found"));
        
        // 4. Create diet log (copy data from SessionMeal)
        DietLog dietLog = DietLog.builder()
            .userId(userId)
            .date(LocalDate.now())
            .sessionMealId(sessionMealId)
            .meal(meal)
            .mealName(meal.getName())
            .quantity(sessionMeal.getPlannedQuantity())
            .totalCalories(sessionMeal.getPlannedCalories())
            .totalProtein(sessionMeal.getPlannedProtein())
            .totalCarbs(sessionMeal.getPlannedCarbs())
            .totalFat(sessionMeal.getPlannedFat())
            .totalFiber(sessionMeal.getPlannedFiber())
            .notes("Completed as planned")
            .build();
        
        dietLog = dietLogRepository.save(dietLog);
        
        // 5. Update session meal status to COMPLETED
        sessionMeal.setCompletionStatus(SessionMeal.CompletionStatus.COMPLETED);
        sessionMealRepository.save(sessionMeal);
        
        log.info("Completed meal as planned: {} with {} calories", 
            dietLog.getLogId(), dietLog.getTotalCalories());
        
        return dietLog;
    }
    
    /**
     * Manual log meal (not from plan)
     */
    @Transactional
    public DietLog logMeal(String userId, UUID mealId, Double quantity, String notes) {
        log.info("Manually logging meal: {} for user: {}", mealId, userId);
        
        // 1. Get meal info
        Meal meal = mealRepository.findById(mealId)
            .orElseThrow(() -> new RuntimeException("Meal not found"));
        
        // 2. Calculate nutritional values
        double ratio = quantity;
        if (Boolean.TRUE.equals(meal.getIsIngredient())) {
            // Ingredient: quantity is in grams, nutrition is per 100g
            ratio = quantity / 100.0;
        }
        
        // 3. Create diet log
        DietLog dietLog = DietLog.builder()
            .userId(userId)
            .date(LocalDate.now())
            .meal(meal)
            .mealName(meal.getName())
            .quantity(quantity)
            .totalCalories(meal.getCalories() * ratio)
            .totalProtein(meal.getProtein() * ratio)
            .totalCarbs(meal.getCarbs() * ratio)
            .totalFat(meal.getFat() * ratio)
            .totalFiber((meal.getFiber() != null ? meal.getFiber() : 0.0) * ratio)
            .notes(notes)
            .build();
        
        dietLog = dietLogRepository.save(dietLog);
        
        log.info("Manually logged meal: {} with {} calories", 
            dietLog.getLogId(), dietLog.getTotalCalories());
        
        return dietLog;
    }
}
