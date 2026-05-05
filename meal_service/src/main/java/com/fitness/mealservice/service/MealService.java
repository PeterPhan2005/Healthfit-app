package com.fitness.mealservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.mealservice.client.UserClient;
import com.fitness.mealservice.client.WorkoutClient;
import com.fitness.mealservice.dto.*;
import com.fitness.mealservice.entity.*;
import com.fitness.mealservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class MealService {
    private final MealRepository mealRepository;
    private final DietLogRepository dietLogRepository;
    private final MealPlanRepository mealPlanRepository;
    private final UserClient userClient;
    private final WorkoutClient workoutClient;
    
    public DailyDietResponse getDailyPlan(String userId) {
        // 1. Get TDEE from User Service
        double tdee = 2000.0; // Default value
        try {
            ApiResponse<UserProfileResponse> userResponse = userClient.getUserProfile(userId);
            if (userResponse.isSuccess() && userResponse.getData() != null) {
                tdee = userResponse.getData().getAdjustedTdee();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch user profile: " + e.getMessage());
        }
        
        // 2. Get Workout Status from Workout Service
        boolean isRestDay = false;
        try {
            ApiResponse workoutRes = workoutClient.getTodayStatus(userId);
            if (workoutRes.isSuccess()) {
                // Parse data từ workout service
                // Endpoint trả về data là boolean (false = active day)
                if (workoutRes.getData() != null) {
                    isRestDay = (Boolean) workoutRes.getData();
                }
            }
        } catch (Exception e) {
            System.out.println("Workout service unavailable: " + e.getMessage());
        }
        
        // 3. Smart Calculation
        double targetCalories;
        String advice;
        
        if (isRestDay) {
            targetCalories = tdee - 200;
            advice = "Hôm nay nghỉ ngơi. Ưu tiên Low Carb để giảm mỡ.";
        } else {
            targetCalories = tdee + 300;
            advice = "Hôm nay có lịch tập. Nạp High Carb để có sức!";
        }
        
        // 4. [UPDATE] Chọn món cho HÔM NAY - DÙNG CHUNG LOGIC VỚI WEEKLY
        LocalDate today = LocalDate.now();
        DailyMealPlanResponse dailyPlan = generateDailyPlan(userId, today, isRestDay);
        
        Meal breakfast = dailyPlan.getBreakfast();
        Meal lunch = dailyPlan.getLunch();
        Meal dinner = dailyPlan.getDinner();
        Meal snack = dailyPlan.getSnack();
        
        // 5. Calculate Consumed Today (Including Macros)
        List<DietLog> todayLogs = dietLogRepository.findByUserIdAndDate(userId, today);
        double consumedCal = 0;
        double consumedP = 0, consumedC = 0, consumedF = 0, consumedFiber = 0;
        
        for (DietLog log : todayLogs) {
            consumedCal += log.getTotalCalories() != null ? log.getTotalCalories() : 0;
            consumedP += log.getTotalProtein() != null ? log.getTotalProtein() : 0;
            consumedC += log.getTotalCarbs() != null ? log.getTotalCarbs() : 0;
            consumedF += log.getTotalFat() != null ? log.getTotalFat() : 0;
            consumedFiber += log.getTotalFiber() != null ? log.getTotalFiber() : 0;
        }
        
        // 6. Calculate Balance Status
        double diff = targetCalories - consumedCal;
        String status;
        if (diff > 100) status = "DEFICIT";      // Còn thiếu > 100 calo
        else if (diff < -100) status = "SURPLUS"; // Đã ăn lố > 100 calo
        else status = "BALANCED";                 // Trong khoảng +/- 100
        
        // 7. Calculate Target Macros (Simple ratio)
        // Protein: 30% of calories (1g = 4 kcal)
        // Carbs: 40% of calories (1g = 4 kcal)
        // Fat: 30% of calories (1g = 9 kcal)
        // Fiber: 25-30g per day (standard recommendation)
        double targetProtein = (targetCalories * 0.30) / 4;
        double targetCarbs = (targetCalories * 0.40) / 4;
        double targetFat = (targetCalories * 0.30) / 9;
        double targetFiber = 25.0; // Standard daily recommendation
        
        // 8. Build Response
        DailyDietResponse res = new DailyDietResponse();
        
        // Tracking stats
        res.setTargetCalories(targetCalories);
        res.setCaloriesConsumed(consumedCal);
        res.setRemainingCalories(diff);
        res.setBalanceStatus(status);
        res.setAdvice(advice);
        
        // Current macros
        res.setCurrentProtein(consumedP);
        res.setCurrentCarbs(consumedC);
        res.setCurrentFat(consumedF);
        res.setCurrentFiber(consumedFiber);
        
        // Target macros
        res.setTargetProtein(targetProtein);
        res.setTargetCarbs(targetCarbs);
        res.setTargetFat(targetFat);
        res.setTargetFiber(targetFiber);
        
        // Menu suggestions (Đã sắp xếp gọn gàng)
        res.setBreakfast(breakfast);
        res.setLunch(lunch);
        res.setDinner(dinner);
        res.setSnack(snack);
        
        return res;
    }
    
    public void logMeal(String userId, LogMealRequest req) {
        Meal meal = mealRepository.findById(req.getMealId())
            .orElseThrow(() -> new RuntimeException("Meal not found"));
        
        DietLog log = new DietLog();
        log.setUserId(userId);
        log.setDate(LocalDate.now());
        log.setMeal(meal);
        log.setMealName(meal.getName());
        
        double ratio = 0;
        
        // CASE 1: Là nguyên liệu (Database lưu dinh dưỡng cho 100g)
        if (Boolean.TRUE.equals(meal.getIsIngredient())) {
            // Quy ước: Frontend PHẢI gửi quantity là số gram (VD: 200g)
            // Nếu user nhập "1 cái ức gà", Frontend phải tự quy đổi ra ~200g trước khi gọi API
            ratio = req.getQuantity() / 100.0;
            log.setQuantity(req.getQuantity()); // Lưu 200 (g)
        } 
        // CASE 2: Là món ăn (Database lưu dinh dưỡng cho 1 suất/cái/bát)
        else {
            // Frontend gửi số lượng suất (VD: 1.5 bát)
            ratio = req.getQuantity(); 
            log.setQuantity(req.getQuantity()); // Lưu 1.5 (suất)
        }
        
        // Tính toán Macro dựa trên ratio
        log.setTotalCalories(meal.getCalories() * ratio);
        log.setTotalProtein(meal.getProtein() * ratio);
        log.setTotalCarbs(meal.getCarbs() * ratio);
        log.setTotalFat(meal.getFat() * ratio);
        log.setTotalFiber(meal.getFiber() != null ? meal.getFiber() * ratio : 0.0);
        
        dietLogRepository.save(log);
    }
    
    public List<Meal> getAllIngredients() {
        return mealRepository.findByIsIngredientTrue();
    }
    
    public List<Meal> searchMeals(String query) {
        return mealRepository.findByNameContainingIgnoreCase(query);
    }
    
    // NEW: Get today's plan from weekly plan (ensures consistency)
    public DailyDietResponse getTodayPlanFromWeekly(String userId) {
        LocalDate today = LocalDate.now();
        
        // 1. Get TDEE and workout status for target calories calculation
        double tdee = 2000.0; // Default value
        try {
            ApiResponse<UserProfileResponse> userResponse = userClient.getUserProfile(userId);
            if (userResponse.isSuccess() && userResponse.getData() != null) {
                tdee = userResponse.getData().getAdjustedTdee();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch user profile: " + e.getMessage());
        }
        boolean isRestDay = false;
        
        try {
            ApiResponse workoutRes = workoutClient.getTodayStatus(userId);
            if (workoutRes.isSuccess() && workoutRes.getData() != null) {
                isRestDay = (Boolean) workoutRes.getData();
            }
        } catch (Exception e) {
            System.out.println("Workout service unavailable: " + e.getMessage());
        }
        
        double targetCalories = isRestDay ? tdee - 200 : tdee + 300;
        String advice = isRestDay ? "Hôm nay nghỉ ngơi. Ưu tiên Low Carb để giảm mỡ." 
                                   : "Hôm nay có lịch tập. Nạp High Carb để có sức!";
        
        // 2. Get weekly plan and find today's meals
        WeeklyPlanResponse weeklyPlan = getWeeklyPlan(userId);
        DailyMealPlanResponse todayMeals = weeklyPlan.getDays().stream()
            .filter(day -> day.getDate().equals(today.toString()))
            .findFirst()
            .orElse(null);
        
        // 3. If today not found in weekly plan (shouldn't happen), generate fresh
        if (todayMeals == null) {
            todayMeals = generateDailyPlan(userId, today, isRestDay);
        }
        
        // 4. Calculate consumed stats
        List<DietLog> todayLogs = dietLogRepository.findByUserIdAndDate(userId, today);
        double consumedCal = 0, consumedP = 0, consumedC = 0, consumedF = 0, consumedFiber = 0;
        
        for (DietLog log : todayLogs) {
            consumedCal += log.getTotalCalories() != null ? log.getTotalCalories() : 0;
            consumedP += log.getTotalProtein() != null ? log.getTotalProtein() : 0;
            consumedC += log.getTotalCarbs() != null ? log.getTotalCarbs() : 0;
            consumedF += log.getTotalFat() != null ? log.getTotalFat() : 0;
            consumedFiber += log.getTotalFiber() != null ? log.getTotalFiber() : 0;
        }
        
        double diff = targetCalories - consumedCal;
        String status = diff > 100 ? "DEFICIT" : (diff < -100 ? "SURPLUS" : "BALANCED");
        
        // 5. Calculate target macros
        double targetProtein = (targetCalories * 0.30) / 4;
        double targetCarbs = (targetCalories * 0.40) / 4;
        double targetFat = (targetCalories * 0.30) / 9;
        double targetFiber = 25.0;
        
        // 6. Build response
        DailyDietResponse res = new DailyDietResponse();
        res.setTargetCalories(targetCalories);
        res.setCaloriesConsumed(consumedCal);
        res.setRemainingCalories(diff);
        res.setBalanceStatus(status);
        res.setAdvice(advice);
        
        res.setCurrentProtein(consumedP);
        res.setCurrentCarbs(consumedC);
        res.setCurrentFat(consumedF);
        res.setCurrentFiber(consumedFiber);
        
        res.setTargetProtein(targetProtein);
        res.setTargetCarbs(targetCarbs);
        res.setTargetFat(targetFat);
        res.setTargetFiber(targetFiber);
        
        res.setBreakfast(todayMeals.getBreakfast());
        res.setLunch(todayMeals.getLunch());
        res.setDinner(todayMeals.getDinner());
        res.setSnack(todayMeals.getSnack());
        
        return res;
    }
    
    // API chính: Lấy lịch tuần
    // DEPRECATED: Old methods - MealPlan structure changed to 4-week plan
    // Use MealPlanService.generateMealPlan() instead
    
    public WeeklyPlanResponse getActiveMealPlan(String userId) {
        // Return null - force use of new 4-week plan API
        return null;
    }
    
    public WeeklyPlanResponse getWeeklyPlan(String userId) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today;
        
        // Generate new plan for next 7 days from today (temporary - no DB save)
        List<DailyMealPlanResponse> dailyPlans = new ArrayList<>();
        
        // Get all meals for shuffling
        List<Meal> allBreakfast = mealRepository.findByType(Meal.MealType.BREAKFAST);
        List<Meal> allMain = mealRepository.findByType(Meal.MealType.MAIN_DISH);
        List<Meal> allSnack = mealRepository.findByType(Meal.MealType.SNACK);
        
        // Shuffle to avoid repetition from previous plan
        java.util.Collections.shuffle(allBreakfast);
        java.util.Collections.shuffle(allMain);
        java.util.Collections.shuffle(allSnack);
        
        // Workout days pattern (Mon, Wed, Fri)
        java.util.List<java.time.DayOfWeek> workoutDays = java.util.List.of(
            java.time.DayOfWeek.MONDAY, 
            java.time.DayOfWeek.WEDNESDAY, 
            java.time.DayOfWeek.FRIDAY
        );
        
        // ✅ NEW: Track used meals this week (like fitness-service skeleton pool)
        java.util.Set<java.util.UUID> usedMealIdsThisWeek = new java.util.HashSet<>();
        
        // Generate 7 days with pool rotation
        Random random = new Random();
        for (int i = 0; i < 7; i++) {
            LocalDate currentDate = startDate.plusDays(i);
            boolean isActive = workoutDays.contains(currentDate.getDayOfWeek());
            
            // ✅ Create working pools for this day (removed meals won't repeat in same day)
            List<Meal> workingBreakfast = new ArrayList<>(allBreakfast);
            List<Meal> workingMain = new ArrayList<>(allMain);
            List<Meal> workingSnack = new ArrayList<>(allSnack);
            
            DailyMealPlanResponse daily = generateDailyPlanWithPool(
                workingBreakfast, workingMain, workingSnack, 
                !isActive, random, usedMealIdsThisWeek
            );
            daily.setDate(currentDate.toString());
            daily.setDayOfWeek(currentDate.getDayOfWeek().toString());
            daily.setWorkoutDay(isActive);
            
            dailyPlans.add(daily);
        }
        
        WeeklyPlanResponse response = new WeeklyPlanResponse();
        response.setFromDate(startDate.toString());
        response.setToDate(startDate.plusDays(6).toString());
        response.setDays(dailyPlans);
        
        // NOTE: No longer save to database - use MealPlanService for 4-week plans
        // This method is for backward compatibility only
        
        return response;
    }
    
    // Range Stats: Phân tích xu hướng dinh dưỡng theo khoảng thời gian
    public List<Map<String, Object>> getRangeStats(String userId, LocalDate from, LocalDate to) {
        List<DietLog> logs = dietLogRepository.findByUserIdAndDateBetween(userId, from, to);
        
        // Group by Date
        Map<LocalDate, List<DietLog>> grouped = logs.stream()
            .collect(java.util.stream.Collectors.groupingBy(DietLog::getDate));
            
        // Tạo list kết quả liên tục (kể cả ngày không log cũng trả về 0 để biểu đồ đẹp)
        List<Map<String, Object>> result = new ArrayList<>();
        
        // Get TDEE once for base calculation
        double tdee = 2000.0; // Default value
        try {
            ApiResponse<UserProfileResponse> userResponse = userClient.getUserProfile(userId);
            if (userResponse.isSuccess() && userResponse.getData() != null) {
                tdee = userResponse.getData().getAdjustedTdee();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch user profile: " + e.getMessage());
        }
        
        final double baseTdee = tdee;
        
        // Lặp từ ngày bắt đầu đến kết thúc
        from.datesUntil(to.plusDays(1)).forEach(date -> {
            double consumed = 0;
            if (grouped.containsKey(date)) {
                consumed = grouped.get(date).stream()
                    .mapToDouble(l -> l.getTotalCalories() != null ? l.getTotalCalories() : 0)
                    .sum();
            }
            
            // Calculate target calories based on workout day (same logic as getDailyPlan)
            boolean isRestDay = false;
            try {
                ApiResponse workoutRes = workoutClient.getStatusByDate(userId, date);
                if (workoutRes.isSuccess() && workoutRes.getData() != null) {
                    isRestDay = (Boolean) workoutRes.getData();
                }
            } catch (Exception e) {
                // Default to rest day if workout service unavailable
            }
            
            double targetCalories = isRestDay ? baseTdee - 200 : baseTdee + 300;
            
            Map<String, Object> dayStat = new java.util.HashMap<>();
            dayStat.put("date", date);
            dayStat.put("consumed", Math.round(consumed));
            dayStat.put("target", Math.round(targetCalories));
            dayStat.put("difference", Math.round(consumed - targetCalories));
            result.add(dayStat);
        });
        
        return result;
    }
    
    // Helper: Chọn món từ list, ưu tiên Category, nếu không có thì lấy random
    private Meal pickMeal(List<Meal> meals, Meal.MealCategory priorityCat, java.util.Random random) {
        return pickMeal(meals, priorityCat, random, java.util.Collections.emptySet());
    }
    
    // Helper pickMeal nâng cấp với tag blacklist
    private Meal pickMeal(List<Meal> meals, Meal.MealCategory priorityCat, java.util.Random random, java.util.Set<String> avoidTags) {
        // Lọc theo Category VÀ tránh Tags
        List<Meal> candidates = meals.stream()
            .filter(m -> (m.getCategory() == priorityCat || m.getCategory() == Meal.MealCategory.BALANCED))
            .filter(m -> java.util.Collections.disjoint(m.getTags(), avoidTags)) // Kiểm tra không trùng tag cấm
            .collect(java.util.stream.Collectors.toList());

        if (candidates.isEmpty()) return null;
        return candidates.get(random.nextInt(candidates.size()));
    }
    
    // ✅ NEW: Pick meal from pool with used meals tracking (like fitness-service)
    private Meal pickMealFromPool(List<Meal> pool, Meal.MealCategory priorityCat, 
                                  java.util.Random random, java.util.Set<String> avoidTags,
                                  java.util.Set<java.util.UUID> usedMealIds) {
        // Priority 1: Match category + not used this week + avoid tags
        List<Meal> candidates = pool.stream()
            .filter(m -> !usedMealIds.contains(m.getMealId())) // ✅ Prefer unused
            .filter(m -> (m.getCategory() == priorityCat || m.getCategory() == Meal.MealCategory.BALANCED))
            .filter(m -> java.util.Collections.disjoint(m.getTags(), avoidTags))
            .collect(java.util.stream.Collectors.toList());
        
        // Priority 2: Fallback - allow used meals if no unused available
        if (candidates.isEmpty()) {
            candidates = pool.stream()
                .filter(m -> (m.getCategory() == priorityCat || m.getCategory() == Meal.MealCategory.BALANCED))
                .filter(m -> java.util.Collections.disjoint(m.getTags(), avoidTags))
                .collect(java.util.stream.Collectors.toList());
        }
        
        if (candidates.isEmpty()) return null;
        
        Meal selected = candidates.get(random.nextInt(candidates.size()));
        usedMealIds.add(selected.getMealId()); // ✅ Track for this week
        pool.remove(selected); // ✅ Remove from pool to avoid repeat in same day
        return selected;
    }
    
    // ✅ NEW: Generate daily plan with pool rotation (like fitness-service)
    private DailyMealPlanResponse generateDailyPlanWithPool(
            List<Meal> workingBreakfast, List<Meal> workingMain, List<Meal> workingSnack,
            boolean isRestDay, Random random, java.util.Set<java.util.UUID> usedMealIds) {
        
        Meal.MealCategory priorityCat = isRestDay ? Meal.MealCategory.LOW_CARB : Meal.MealCategory.HIGH_CARB;
        
        // 1. Pick lunch first (most important)
        Meal lunch = pickMealFromPool(workingMain, priorityCat, random, 
            java.util.Collections.emptySet(), usedMealIds);
        
        // 2. Create blacklist for dinner based on lunch
        java.util.Set<String> avoidTagsForDinner = new java.util.HashSet<>();
        if (lunch != null && lunch.getTags() != null) {
            if (lunch.getTags().contains("NOODLE")) avoidTagsForDinner.add("NOODLE");
            if (lunch.getTags().contains("BEEF")) avoidTagsForDinner.add("BEEF");
            if (lunch.getTags().contains("PORK")) avoidTagsForDinner.add("PORK");
            if (lunch.getTags().contains("CHICKEN")) avoidTagsForDinner.add("CHICKEN");
        }
        
        // 3. Pick dinner with diversity
        Meal dinner = pickMealFromPool(workingMain, Meal.MealCategory.BALANCED, random, 
            avoidTagsForDinner, usedMealIds);
        if (dinner == null) {
            dinner = pickMealFromPool(workingMain, Meal.MealCategory.BALANCED, random, 
                java.util.Collections.emptySet(), usedMealIds);
        }
        
        // 4. Pick breakfast and snack
        Meal breakfast = pickMealFromPool(workingBreakfast, priorityCat, random, 
            java.util.Collections.emptySet(), usedMealIds);
        Meal snack = pickMealFromPool(workingSnack, priorityCat, random, 
            java.util.Collections.emptySet(), usedMealIds);
        
        DailyMealPlanResponse plan = new DailyMealPlanResponse();
        plan.setBreakfast(breakfast);
        plan.setLunch(lunch);
        plan.setDinner(dinner);
        plan.setSnack(snack);
        
        return plan;
    }
    
    // Generate daily meal plan with truly random selection (for weekly plan generation)
    private DailyMealPlanResponse generateDailyPlanRandom(List<Meal> allBreakfast, List<Meal> allMain, List<Meal> allSnack, boolean isRestDay, Random random) {
        // Priority category
        Meal.MealCategory priorityCat = isRestDay ? Meal.MealCategory.LOW_CARB : Meal.MealCategory.HIGH_CARB;
        
        // 1. Pick lunch first (most important meal)
        Meal lunch = pickMeal(allMain, priorityCat, random, java.util.Collections.emptySet());
        
        // 2. Create blacklist for dinner (avoid duplicate proteins/styles)
        java.util.Set<String> avoidTagsForDinner = new java.util.HashSet<>();
        if (lunch != null && lunch.getTags() != null) {
            if (lunch.getTags().contains("NOODLE")) avoidTagsForDinner.add("NOODLE");
            if (lunch.getTags().contains("BEEF")) avoidTagsForDinner.add("BEEF");
        }
        
        // 3. Pick dinner with diversity
        Meal dinner = pickMeal(allMain, Meal.MealCategory.BALANCED, random, avoidTagsForDinner);
        if (dinner == null) dinner = pickMeal(allMain, Meal.MealCategory.BALANCED, random, java.util.Collections.emptySet());
        
        Meal breakfast = pickMeal(allBreakfast, priorityCat, random);
        Meal snack = pickMeal(allSnack, priorityCat, random);
        
        // Build response
        DailyMealPlanResponse plan = new DailyMealPlanResponse();
        plan.setBreakfast(breakfast);
        plan.setLunch(lunch);
        plan.setDinner(dinner);
        plan.setSnack(snack);
        
        return plan;
    }
    
    // Shared logic: Generate daily meal plan (used by both getDailyPlan and getWeeklyPlan)
    private DailyMealPlanResponse generateDailyPlan(String userId, LocalDate date, boolean isRestDay) {
        // Load DB meals
        List<Meal> allBreakfast = mealRepository.findByType(Meal.MealType.BREAKFAST);
        List<Meal> allMain = mealRepository.findByType(Meal.MealType.MAIN_DISH);
        List<Meal> allSnack = mealRepository.findByType(Meal.MealType.SNACK);
        
        // Deterministic random based on userId + date (for today's plan consistency)
        long seed = userId.hashCode() + date.toEpochDay();
        Random random = new Random(seed);
        
        // Priority category
        Meal.MealCategory priorityCat = isRestDay ? Meal.MealCategory.LOW_CARB : Meal.MealCategory.HIGH_CARB;
        
        // 1. Pick lunch first (most important meal)
        Meal lunch = pickMeal(allMain, priorityCat, random, java.util.Collections.emptySet());
        
        // 2. Create blacklist for dinner (avoid duplicate proteins/styles)
        java.util.Set<String> avoidTagsForDinner = new java.util.HashSet<>();
        if (lunch != null && lunch.getTags() != null) {
            if (lunch.getTags().contains("NOODLE")) avoidTagsForDinner.add("NOODLE");
            if (lunch.getTags().contains("BEEF")) avoidTagsForDinner.add("BEEF");
        }
        
        // 3. Pick dinner with diversity
        Meal dinner = pickMeal(allMain, Meal.MealCategory.BALANCED, random, avoidTagsForDinner);
        if (dinner == null) dinner = pickMeal(allMain, Meal.MealCategory.BALANCED, random, java.util.Collections.emptySet());
        
        Meal breakfast = pickMeal(allBreakfast, priorityCat, random);
        Meal snack = pickMeal(allSnack, priorityCat, random);
        
        // Build response (NO targetCalories in meals, only show in stats)
        DailyMealPlanResponse plan = new DailyMealPlanResponse();
        plan.setBreakfast(breakfast);
        plan.setLunch(lunch);
        plan.setDinner(dinner);
        plan.setSnack(snack);
        
        return plan;
    }
}
