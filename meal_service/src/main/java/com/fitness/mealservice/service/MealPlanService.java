package com.fitness.mealservice.service;

import com.fitness.mealservice.client.UserClient;
import com.fitness.mealservice.client.WorkoutServiceClient;
import com.fitness.mealservice.dto.ApiResponse;
import com.fitness.mealservice.dto.UserProfileResponse;
import com.fitness.mealservice.entity.*;
import com.fitness.mealservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

/**
 * MealPlanService - Generate 4-week meal plans
 * Similar to WorkoutPlanService in fitness-service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MealPlanService {
    
    private final MealPlanRepository mealPlanRepository;
    private final MealSessionRepository mealSessionRepository;
    private final SessionMealRepository sessionMealRepository;
    private final MealRepository mealRepository;
    private final UserClient userClient;
    private final WorkoutServiceClient workoutServiceClient;
    
    private static final int DEFAULT_WEEKS = 4;
    
    /**
     * Generate 4-week meal plan
     */
    @Transactional
    public MealPlan generateMealPlan(String userId) {
        log.info("Generating 4-week meal plan for user: {}", userId);
        
        // 1. Get user TDEE (adjusted for goal) from User Service
        double adjustedTdee = 2000.0; // Default value
        try {
            ApiResponse<UserProfileResponse> userResponse = userClient.getUserProfile(userId);
            
            if (userResponse.isSuccess() && userResponse.getData() != null) {
                UserProfileResponse userProfile = userResponse.getData();
                adjustedTdee = userProfile.getAdjustedTdee();
                log.info("Fetched user profile: userId={}, tdee={}, goal={}, adjustedTdee={}", 
                    userProfile.getUserId(), userProfile.getTdee(), userProfile.getGoal(), adjustedTdee);
            } else {
                log.warn("Could not fetch user profile, using default TDEE: {}", adjustedTdee);
            }
        } catch (Exception e) {
            log.error("Error fetching user profile: {}", e.getMessage());
            log.warn("Using default TDEE: {}", adjustedTdee);
        }
        
        log.info("User TDEE (adjusted): {} calories", adjustedTdee);
        
        // 2. Deactivate old plans
        deactivateOldPlans(userId);
        
        // 3. Get all meals for generation
        List<Meal> allBreakfast = mealRepository.findByType(Meal.MealType.BREAKFAST);
        List<Meal> allMainDish = mealRepository.findByType(Meal.MealType.MAIN_DISH);
        List<Meal> allSideDish = mealRepository.findByType(Meal.MealType.SIDE_DISH);
        List<Meal> allSnack = mealRepository.findByType(Meal.MealType.SNACK);
        
        if (allBreakfast.isEmpty() || allMainDish.isEmpty()) {
            throw new RuntimeException("Not enough meals in database to generate plan");
        }
        
        log.info("Available meals - Breakfast: {}, Main Dish: {}, Side Dish: {}, Snack: {}",
            allBreakfast.size(), allMainDish.size(), allSideDish.size(), allSnack.size());        // 4. Create meal plan
        MealPlan plan = MealPlan.builder()
            .userId(userId)
            .weeksDuration(DEFAULT_WEEKS)
            .startDate(LocalDate.now())
            .isActive(true)
            .build();
        
        plan = mealPlanRepository.save(plan);
        log.info("Created meal plan: {}", plan.getPlanId());
        
        // 5. Generate sessions for all 4 weeks
        generateAllWeeksSessions(plan, userId, adjustedTdee, allBreakfast, allMainDish, allSideDish, allSnack);
        
        log.info("Successfully generated 4-week meal plan with 7 days per week");
        
        return plan;
    }
    
    /**
     * Deactivate old active plans for user
     */
    @Transactional
    public void deactivateOldPlans(String userId) {
        Optional<MealPlan> activePlan = mealPlanRepository.findByUserIdAndIsActiveTrue(userId);
        if (activePlan.isPresent()) {
            MealPlan plan = activePlan.get();
            plan.setIsActive(false);
            mealPlanRepository.save(plan);
            log.info("Deactivated old meal plan: {}", plan.getPlanId());
        }
    }
    
    /**
     * Generate sessions for all 4 weeks
     */
    private void generateAllWeeksSessions(
            MealPlan plan,
            String userId,
            double adjustedTdee,
            List<Meal> allBreakfast,
            List<Meal> allMainDish,
            List<Meal> allSideDish,
            List<Meal> allSnack) {
        
        LocalDate today = LocalDate.now();
        LocalDate startOfCurrentWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        
        log.info("Generating 4-week plan starting from week of: {} (Today: {})", startOfCurrentWeek, today);
        
        // Track used meals across all weeks for diversity
        Set<UUID> usedMealIdsAllWeeks = new HashSet<>();
        
        // Shuffle meals for variety
        Collections.shuffle(allBreakfast);
        Collections.shuffle(allMainDish);
        Collections.shuffle(allSideDish);
        Collections.shuffle(allSnack);
        
        // Generate all 4 weeks
        for (int week = 1; week <= DEFAULT_WEEKS; week++) {
            LocalDate weekStart = startOfCurrentWeek.plusWeeks(week - 1);
            generateWeekSessions(
                plan.getPlanId(), week, weekStart, today, userId, adjustedTdee,
                allBreakfast, allMainDish, allSideDish, allSnack, usedMealIdsAllWeeks
            );
        }
    }
    
    /**
     * Generate sessions for one week (7 days)
     */
    private List<MealSession> generateWeekSessions(
            UUID planId,
            int weekNumber,
            LocalDate weekStart,
            LocalDate today,
            String userId,
            double adjustedTdee,
            List<Meal> allBreakfast,
            List<Meal> allMainDish,
            List<Meal> allSideDish,
            List<Meal> allSnack,
            Set<UUID> usedMealIds) {
        
        List<MealSession> sessions = new ArrayList<>();
        
        // Generate all 7 days of the week
        for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
            LocalDate sessionDate = weekStart.plusDays(dayOffset);
            DayOfWeek dayOfWeek = sessionDate.getDayOfWeek();
            
            // Fetch workout info for this specific day
            WorkoutServiceClient.WorkoutDayInfo workoutInfo = 
                workoutServiceClient.getWorkoutDayInfo(userId, sessionDate);
            
            boolean hasWorkout = workoutInfo.getHasWorkout();
            double caloriesBurned = workoutInfo.getCaloriesBurned();
            
            // Calculate target calories: TDEE + calories burned from workout
            double targetCalories = adjustedTdee + caloriesBurned;
            
            // Create meal session
            MealSession session = MealSession.builder()
                .mealPlanId(planId)
                .weekNumber(weekNumber)
                .dayOfWeek(MealSession.DayOfWeek.valueOf(dayOfWeek.name()))
                .sessionDate(sessionDate)
                .isWorkoutDay(hasWorkout)
                .tdee(adjustedTdee)
                .caloriesBurned(caloriesBurned)
                .targetCalories(targetCalories)
                .build();
            
            session = mealSessionRepository.save(session);
            sessions.add(session);
            
            log.debug("Created session for Week {}, {}, Date: {}, Workout: {}, TDEE: {}, Burned: {}, Target: {}", 
                weekNumber, dayOfWeek, sessionDate, hasWorkout, adjustedTdee, caloriesBurned, targetCalories);
            
            // Create working pools for this day
            List<Meal> workingBreakfast = new ArrayList<>(allBreakfast);
            List<Meal> workingMainDish = new ArrayList<>(allMainDish);
            List<Meal> workingSideDish = new ArrayList<>(allSideDish);
            List<Meal> workingSnack = new ArrayList<>(allSnack);
            
            // Generate meals for this day with 30-40-30 distribution
            generateSessionMeals(session, targetCalories, hasWorkout,
                workingBreakfast, workingMainDish, workingSideDish, workingSnack, 
                usedMealIds, sessionDate, today);
        }
        
        return sessions;
    }
    
    /**
     * Generate meals for a session with 30-40-30 distribution
     * Each meal: 1 main dish (60-80% calories) + side dishes (20-40% calories)
     */
    private void generateSessionMeals(
            MealSession session,
            double targetCalories,
            boolean hasWorkout,
            List<Meal> workingBreakfast,
            List<Meal> workingMainDish,
            List<Meal> workingSideDish,
            List<Meal> workingSnack,
            Set<UUID> usedMealIds,
            LocalDate sessionDate,
            LocalDate today) {
        
        Random random = new Random();
        int mealOrder = 1;
        
        // Meal distribution: Breakfast 30%, Lunch 40%, Dinner 30%
        double breakfastCal = targetCalories * 0.30;
        double lunchCal = targetCalories * 0.40;
        double dinnerCal = targetCalories * 0.30;
        
        // 1. BREAKFAST (30%)
        // Main dish: 60-80% of breakfast calories
        double breakfastMainCal = breakfastCal * (0.60 + random.nextDouble() * 0.20); // 60-80%
        Meal breakfastMain = pickMealClosestCalories(workingBreakfast, breakfastMainCal, usedMealIds);
        if (breakfastMain != null) {
            createSessionMeal(session, breakfastMain, SessionMeal.MealType.BREAKFAST, 
                mealOrder++, 1.0, sessionDate, today);
        }
        
        // 2. LUNCH (40% - most important meal)
        // Main dish: 60-80% of lunch calories
        double lunchMainCal = lunchCal * (0.60 + random.nextDouble() * 0.20);
        Meal.MealCategory priorityCat = hasWorkout ? Meal.MealCategory.HIGH_CARB : Meal.MealCategory.BALANCED;
        Meal lunchMain = pickMealClosestCalories(workingMainDish, lunchMainCal, priorityCat, usedMealIds);
        if (lunchMain != null) {
            createSessionMeal(session, lunchMain, SessionMeal.MealType.LUNCH, 
                mealOrder++, 1.0, sessionDate, today);
            
            // Side dishes for lunch (remaining calories)
            double lunchSideCal = lunchCal - (lunchMain.getCalories() != null ? lunchMain.getCalories() : 0);
            if (lunchSideCal > 50 && !workingSideDish.isEmpty()) {
                Meal lunchSide = pickMealClosestCalories(workingSideDish, lunchSideCal, usedMealIds);
                if (lunchSide != null) {
                    double quantity = lunchSideCal / (lunchSide.getCalories() != null ? lunchSide.getCalories() : 1);
                    createSessionMeal(session, lunchSide, SessionMeal.MealType.LUNCH, 
                        mealOrder++, quantity, sessionDate, today);
                }
            }
        }
        
        // 3. DINNER (30%)
        // Main dish: 60-80%, avoid duplicate proteins from lunch
        double dinnerMainCal = dinnerCal * (0.60 + random.nextDouble() * 0.20);
        Set<String> avoidTags = new HashSet<>();
        if (lunchMain != null && lunchMain.getTags() != null) {
            lunchMain.getTags().stream()
                .filter(tag -> tag.matches("BEEF|PORK|CHICKEN|FISH"))
                .forEach(avoidTags::add);
        }
        
        Meal dinnerMain = pickMealClosestCalories(workingMainDish, dinnerMainCal, avoidTags, usedMealIds);
        if (dinnerMain != null) {
            createSessionMeal(session, dinnerMain, SessionMeal.MealType.DINNER, 
                mealOrder++, 1.0, sessionDate, today);
            
            // Side dishes for dinner
            double dinnerSideCal = dinnerCal - (dinnerMain.getCalories() != null ? dinnerMain.getCalories() : 0);
            if (dinnerSideCal > 50 && !workingSideDish.isEmpty()) {
                Meal dinnerSide = pickMealClosestCalories(workingSideDish, dinnerSideCal, usedMealIds);
                if (dinnerSide != null) {
                    double quantity = dinnerSideCal / (dinnerSide.getCalories() != null ? dinnerSide.getCalories() : 1);
                    createSessionMeal(session, dinnerSide, SessionMeal.MealType.DINNER, 
                        mealOrder++, quantity, sessionDate, today);
                }
            }
        }
        
        // 4. SNACKS (if needed for workout days)
        if (hasWorkout && !workingSnack.isEmpty()) {
            Meal snack = workingSnack.get(random.nextInt(workingSnack.size()));
            createSessionMeal(session, snack, SessionMeal.MealType.SNACK, 
                mealOrder++, 1.0, sessionDate, today);
            usedMealIds.add(snack.getMealId());
            workingSnack.remove(snack);
        }
    }
    
    /**
     * Create SessionMeal with proper status (PENDING for future, SKIPPED for past)
     */
    private void createSessionMeal(
            MealSession session,
            Meal meal,
            SessionMeal.MealType mealType,
            int mealOrder,
            double quantity,
            LocalDate sessionDate,
            LocalDate today) {
        
        // Determine status based on date (similar to WorkoutService)
        SessionMeal.CompletionStatus status = sessionDate.isBefore(today)
            ? SessionMeal.CompletionStatus.SKIPPED
            : SessionMeal.CompletionStatus.PENDING;
        
        // Calculate planned macros based on quantity
        SessionMeal sessionMeal = SessionMeal.builder()
            .mealSessionId(session.getSessionId())
            .mealId(meal.getMealId())
            .mealType(mealType)
            .mealOrder(mealOrder)
            .plannedQuantity(quantity)
            .plannedCalories(meal.getCalories() != null ? meal.getCalories() * quantity : 0)
            .plannedProtein(meal.getProtein() != null ? meal.getProtein() * quantity : 0)
            .plannedCarbs(meal.getCarbs() != null ? meal.getCarbs() * quantity : 0)
            .plannedFat(meal.getFat() != null ? meal.getFat() * quantity : 0)
            .plannedFiber(meal.getFiber() != null ? meal.getFiber() * quantity : 0)
            .completionStatus(status)
            .build();
        
        sessionMealRepository.save(sessionMeal);
    }
    
    /**
     * Pick meal closest to target calories (prefer unused)
     */
    private Meal pickMealClosestCalories(List<Meal> pool, double targetCal, Set<UUID> usedMealIds) {
        if (pool.isEmpty()) return null;
        
        // Prefer unused meals
        List<Meal> unused = pool.stream()
            .filter(m -> !usedMealIds.contains(m.getMealId()))
            .toList();
        
        List<Meal> searchPool = unused.isEmpty() ? pool : unused;
        
        Meal closest = searchPool.stream()
            .filter(m -> m.getCalories() != null && m.getCalories() > 0)
            .min(Comparator.comparingDouble(m -> Math.abs(m.getCalories() - targetCal)))
            .orElse(null);
        
        if (closest != null) {
            usedMealIds.add(closest.getMealId());
            pool.remove(closest);
        }
        
        return closest;
    }
    
    /**
     * Pick meal closest to target calories with category preference
     */
    private Meal pickMealClosestCalories(List<Meal> pool, double targetCal, 
                                        Meal.MealCategory preferredCat, Set<UUID> usedMealIds) {
        if (pool.isEmpty()) return null;
        
        // Try preferred category first
        List<Meal> preferred = pool.stream()
            .filter(m -> !usedMealIds.contains(m.getMealId()))
            .filter(m -> m.getCategory() == preferredCat || m.getCategory() == Meal.MealCategory.BALANCED)
            .toList();
        
        if (preferred.isEmpty()) {
            return pickMealClosestCalories(pool, targetCal, usedMealIds);
        }
        
        Meal closest = preferred.stream()
            .filter(m -> m.getCalories() != null && m.getCalories() > 0)
            .min(Comparator.comparingDouble(m -> Math.abs(m.getCalories() - targetCal)))
            .orElse(null);
        
        if (closest != null) {
            usedMealIds.add(closest.getMealId());
            pool.remove(closest);
        }
        
        return closest;
    }
    
    /**
     * Pick meal closest to target calories avoiding certain tags (e.g., protein types)
     */
    private Meal pickMealClosestCalories(List<Meal> pool, double targetCal, 
                                        Set<String> avoidTags, Set<UUID> usedMealIds) {
        if (pool.isEmpty()) return null;
        
        // Filter meals without avoided tags
        List<Meal> filtered = pool.stream()
            .filter(m -> !usedMealIds.contains(m.getMealId()))
            .filter(m -> Collections.disjoint(m.getTags(), avoidTags))
            .toList();
        
        if (filtered.isEmpty()) {
            return pickMealClosestCalories(pool, targetCal, usedMealIds);
        }
        
        Meal closest = filtered.stream()
            .filter(m -> m.getCalories() != null && m.getCalories() > 0)
            .min(Comparator.comparingDouble(m -> Math.abs(m.getCalories() - targetCal)))
            .orElse(null);
        
        if (closest != null) {
            usedMealIds.add(closest.getMealId());
            pool.remove(closest);
        }
        
        return closest;
    }
}
