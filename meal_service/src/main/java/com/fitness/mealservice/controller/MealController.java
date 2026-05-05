package com.fitness.mealservice.controller;

import com.fitness.mealservice.dto.*;
import com.fitness.mealservice.entity.DietLog;
import com.fitness.mealservice.entity.Meal;
import com.fitness.mealservice.repository.DietLogRepository;
import com.fitness.mealservice.repository.MealRepository;
import com.fitness.mealservice.service.MealService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1/meals")
@RequiredArgsConstructor
public class MealController {
    private final MealService mealService;
    private final DietLogRepository dietLogRepository;
    private final MealRepository mealRepository;
    private final com.fitness.mealservice.service.MealPlanService mealPlanService;
    private final com.fitness.mealservice.service.MealLogService mealLogService;
    private final com.fitness.mealservice.repository.MealPlanRepository mealPlanRepository;
    private final com.fitness.mealservice.repository.MealSessionRepository mealSessionRepository;
    private final com.fitness.mealservice.repository.SessionMealRepository sessionMealRepository;
    
    // ===== NEW 4-WEEK PLAN ENDPOINTS =====
    
    /**
     * Generate new 4-week meal plan (similar to workout plan generation)
     */
    @PostMapping("/plan/generate/4weeks")
    public ResponseEntity<ApiResponse> generate4WeekPlan(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        try {
            var plan = mealPlanService.generateMealPlan(userId);
            return ResponseEntity.ok(new ApiResponse(true, "4-week meal plan generated successfully", Map.of("planId", plan.getPlanId())));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(false, "Error generating meal plan: " + e.getMessage(), null));
        }
    }
    
    /**
     * Get active 4-week meal plan with all sessions and meals
     */
    @GetMapping("/plan/active/detailed")
    public ResponseEntity<ApiResponse> getActivePlanDetailed(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        try {
            var activePlan = mealPlanRepository.findByUserIdAndIsActiveTrue(userId);
            if (activePlan.isEmpty()) {
                return ResponseEntity.ok(new ApiResponse(true, "No active meal plan", null));
            }
            
            var plan = activePlan.get();
            var sessions = mealSessionRepository.findByMealPlanIdOrderBySessionDateAsc(plan.getPlanId());
            
            // Build response with meals
            MealPlanResponseDTO response = new MealPlanResponseDTO();
            response.setPlanId(plan.getPlanId());
            response.setUserId(plan.getUserId());
            response.setWeeksDuration(plan.getWeeksDuration());
            response.setStartDate(plan.getStartDate());
            response.setIsActive(plan.getIsActive());
            
            List<MealPlanResponseDTO.MealSessionDTO> sessionDTOs = new ArrayList<>();
            for (var session : sessions) {
                var sessionMeals = sessionMealRepository.findByMealSessionIdOrderByMealOrderAsc(session.getSessionId());
                
                MealPlanResponseDTO.MealSessionDTO sessionDTO = new MealPlanResponseDTO.MealSessionDTO();
                sessionDTO.setSessionId(session.getSessionId());
                sessionDTO.setWeekNumber(session.getWeekNumber());
                sessionDTO.setDayOfWeek(session.getDayOfWeek().name());
                sessionDTO.setSessionDate(session.getSessionDate());
                sessionDTO.setIsWorkoutDay(session.getIsWorkoutDay());
                sessionDTO.setTdee(session.getTdee());
                sessionDTO.setCaloriesBurned(session.getCaloriesBurned());
                sessionDTO.setTargetCalories(session.getTargetCalories());
                
                List<MealPlanResponseDTO.SessionMealDTO> mealDTOs = new ArrayList<>();
                for (var sessionMeal : sessionMeals) {
                    var meal = mealRepository.findById(sessionMeal.getMealId()).orElse(null);
                    if (meal == null) continue;
                    
                    MealPlanResponseDTO.SessionMealDTO mealDTO = new MealPlanResponseDTO.SessionMealDTO();
                    mealDTO.setId(sessionMeal.getId());
                    mealDTO.setMealId(meal.getMealId().toString());
                    mealDTO.setMealType(sessionMeal.getMealType().name());
                    mealDTO.setMealName(meal.getName());
                    mealDTO.setDescription(meal.getDescription());
                    mealDTO.setMealOrder(sessionMeal.getMealOrder());
                    mealDTO.setPlannedQuantity(sessionMeal.getPlannedQuantity());
                    mealDTO.setPlannedCalories(sessionMeal.getPlannedCalories());
                    mealDTO.setPlannedProtein(sessionMeal.getPlannedProtein());
                    mealDTO.setPlannedCarbs(sessionMeal.getPlannedCarbs());
                    mealDTO.setPlannedFat(sessionMeal.getPlannedFat());
                    mealDTO.setPlannedFiber(sessionMeal.getPlannedFiber());
                    mealDTO.setCompletionStatus(sessionMeal.getCompletionStatus().name());
                    mealDTO.setUnit(meal.getUnit());
                    mealDTO.setCategory(meal.getCategory().name());
                    mealDTO.setTags(meal.getTags() != null ? new ArrayList<>(meal.getTags()) : new ArrayList<>());
                    
                    mealDTOs.add(mealDTO);
                }
                
                sessionDTO.setMeals(mealDTOs);
                sessionDTOs.add(sessionDTO);
            }
            
            response.setSessions(sessionDTOs);
            
            return ResponseEntity.ok(new ApiResponse(true, "Active 4-week meal plan retrieved", response));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(false, "Error retrieving meal plan: " + e.getMessage(), null));
        }
    }
    
    /**
     * Complete session meal as planned (log from 4-week plan)
     */
    @PostMapping("/plan/complete/{sessionMealId}")
    public ResponseEntity<ApiResponse> completeSessionMealAsPlanned(
            @PathVariable UUID sessionMealId,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        try {
            var dietLog = mealLogService.completeAsPlanned(sessionMealId, userId);
            return ResponseEntity.ok(new ApiResponse(true, "Meal completed as planned", dietLog));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(false, "Error completing meal: " + e.getMessage(), null));
        }
    }
    
    // ===== OLD ENDPOINTS (BACKWARD COMPATIBILITY) =====
    
    // Xem gợi ý món ăn hôm nay (Lấy từ weekly plan để khớp)
    @GetMapping("/plan/today")
    public ResponseEntity<ApiResponse> getTodayPlan(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        var plan = mealService.getTodayPlanFromWeekly(userId);
        return ResponseEntity.ok(new ApiResponse(true, "Gợi ý món ăn hôm nay", plan));
    }
    
    // Tạo/Tái tạo lịch ăn tuần (Button: "Tạo lại lịch ăn") - Now generates 4-week plan
    @PostMapping("/plan/generate")
    public ResponseEntity<ApiResponse> generateWeeklyPlan(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        try {
            // Generate new 4-week plan
            var plan = mealPlanService.generateMealPlan(userId);
            return ResponseEntity.ok(new ApiResponse(true, "4-week meal plan generated!", Map.of("planId", plan.getPlanId())));
        } catch (Exception e) {
            // Fallback to old weekly plan if error
            var plan = mealService.getWeeklyPlan(userId);
            return ResponseEntity.ok(new ApiResponse(true, "Lịch ăn 7 ngày đã được tạo!", plan));
        }
    }
    
    @PostMapping("/log")
    public ResponseEntity<ApiResponse> logMeal(@RequestBody LogMealRequest request, Authentication auth) {
        String userId = (String) auth.getPrincipal();
        mealService.logMeal(userId, request);
        return ResponseEntity.ok(new ApiResponse(true, "Meal logged successfully", null));
    }
    
    // 1. API hỗ trợ Dropdown (Load toàn bộ nguyên liệu)
    @GetMapping("/ingredients")
    public ResponseEntity<ApiResponse> getAllIngredients() {
        List<Meal> ingredients = mealService.getAllIngredients();
        return ResponseEntity.ok(new ApiResponse(true, "Ingredients fetched for dropdown", ingredients));
    }
    
    // 2. API Search (Dành cho thanh tìm kiếm nếu user không thích lướt dropdown)
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchMeal(@RequestParam String query) {
        List<Meal> results = mealService.searchMeals(query);
        return ResponseEntity.ok(new ApiResponse(true, "Search results", results));
    }
    
    // 3. API Weekly Plan (Lịch ăn 7 ngày)
    @GetMapping("/plan/weekly")
    public ResponseEntity<ApiResponse> getWeeklyPlan(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        var plan = mealService.getWeeklyPlan(userId);
        return ResponseEntity.ok(new ApiResponse(true, "Weekly plan fetched", plan));
    }
    
    // 4. API Thống kê dinh dưỡng theo ngày
    @GetMapping("/stats/daily")
    public ResponseEntity<ApiResponse> getDailyNutritionStats(
            @RequestParam(required = false) LocalDate date,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        LocalDate queryDate = date != null ? date : LocalDate.now();

        // 1. Lấy mục tiêu (Target) từ User Service hoặc tính lại
        DailyDietResponse plan = mealService.getDailyPlan(userId); // Hàm này đang tính target
        
        // 2. Lấy thực tế đã ăn (Consumed) từ DietLog
        List<DietLog> logs = dietLogRepository.findByUserIdAndDate(userId, queryDate);
        
        // 3. Tổng hợp
        double totalCal = logs.stream().mapToDouble(DietLog::getTotalCalories).sum();
        double totalPro = logs.stream().mapToDouble(DietLog::getTotalProtein).sum();
        double totalCarb = logs.stream().mapToDouble(DietLog::getTotalCarbs).sum();
        double totalFat = logs.stream().mapToDouble(DietLog::getTotalFat).sum();
        double totalFiber = logs.stream().mapToDouble(DietLog::getTotalFiber).sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("date", queryDate);
        stats.put("targetCalories", plan.getTargetCalories());
        stats.put("consumedCalories", totalCal);
        stats.put("remainingCalories", plan.getTargetCalories() - totalCal);
        
        Map<String, Object> macros = new HashMap<>();
        macros.put("protein", Map.of(
            "consumed", totalPro,
            "target", plan.getTargetProtein(),
            "remaining", plan.getTargetProtein() - totalPro
        ));
        macros.put("carbs", Map.of(
            "consumed", totalCarb,
            "target", plan.getTargetCarbs(),
            "remaining", plan.getTargetCarbs() - totalCarb
        ));
        macros.put("fat", Map.of(
            "consumed", totalFat,
            "target", plan.getTargetFat(),
            "remaining", plan.getTargetFat() - totalFat
        ));
        macros.put("fiber", Map.of(
            "consumed", totalFiber,
            "target", plan.getTargetFiber(),
            "remaining", plan.getTargetFiber() - totalFiber
        ));
        
        stats.put("macros", macros);
        stats.put("logs", logs); // Chi tiết các món đã ăn

        return ResponseEntity.ok(new ApiResponse(true, "Thống kê dinh dưỡng ngày", stats));
    }
    
    // 5. API Thống kê theo khoảng thời gian (Range) - Dùng cho biểu đồ
    @GetMapping("/stats/range")
    public ResponseEntity<ApiResponse> getRangeNutritionStats(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        List<Map<String, Object>> stats = mealService.getRangeStats(userId, from, to);
        return ResponseEntity.ok(new ApiResponse(true, "Thống kê dinh dưỡng từ " + from + " đến " + to, stats));
    }
    
    // 6. API Get Lifetime Stats (for dashboard)
    @GetMapping("/stats/lifetime")
    public ResponseEntity<ApiResponse> getLifetimeStats(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        // Calculate lifetime stats from all diet logs
        List<DietLog> allLogs = dietLogRepository.findByUserId(userId);
        
        // Calculate total days logged
        long totalDaysLogged = allLogs.stream()
            .map(DietLog::getDate)
            .distinct()
            .count();
        
        // Calculate total meals logged
        long totalMealsLogged = allLogs.size();
        
        // Calculate total calories consumed
        double totalCalories = allLogs.stream()
            .mapToDouble(log -> log.getTotalCalories() != null ? log.getTotalCalories() : 0)
            .sum();
        
        // Calculate average daily calories
        double avgDailyCalories = totalDaysLogged > 0 ? totalCalories / totalDaysLogged : 0;
        
        // Calculate current streak (consecutive days with at least 1 log)
        int currentStreak = 0;
        LocalDate checkDate = LocalDate.now();
        while (true) {
            LocalDate finalCheckDate = checkDate;
            boolean hasLog = allLogs.stream()
                .anyMatch(log -> log.getDate().equals(finalCheckDate));
            if (!hasLog) break;
            currentStreak++;
            checkDate = checkDate.minusDays(1);
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDaysLogged", totalDaysLogged);
        stats.put("totalMealsLogged", totalMealsLogged);
        stats.put("totalCalories", Math.round(totalCalories));
        stats.put("avgDailyCalories", Math.round(avgDailyCalories));
        stats.put("currentStreak", currentStreak);
        
        return ResponseEntity.ok(new ApiResponse(true, "Lifetime nutrition stats", stats));
    }
    
    // 7. API Get Meal History with Pagination
    @GetMapping("/history")
    public ResponseEntity<ApiResponse> getMealHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        List<DietLog> allLogs;
        if (startDate != null && endDate != null) {
            allLogs = dietLogRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
        } else {
            allLogs = dietLogRepository.findByUserId(userId);
        }
        
        // Sort by date descending
        allLogs.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        
        // Manual pagination
        int start = page * size;
        int end = Math.min(start + size, allLogs.size());
        List<DietLog> pageContent = start < allLogs.size() ? allLogs.subList(start, end) : List.of();
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", pageContent);
        response.put("totalElements", allLogs.size());
        response.put("totalPages", (int) Math.ceil((double) allLogs.size() / size));
        response.put("currentPage", page);
        response.put("pageSize", size);
        
        return ResponseEntity.ok(new ApiResponse(true, "Meal history retrieved", response));
    }
    
    // 8. API Get Active Meal Plan (similar to workout active plan)
    @GetMapping("/plan/active")
    public ResponseEntity<ApiResponse> getActivePlan(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        
        try {
            WeeklyPlanResponse activePlan = mealService.getActiveMealPlan(userId);
            
            if (activePlan == null) {
                return ResponseEntity.ok(new ApiResponse(true, "No active meal plan", null));
            }
            
            // Add metadata
            Map<String, Object> response = new HashMap<>();
            response.put("weeklyPlan", activePlan);
            response.put("createdAt", LocalDate.now().atStartOfDay());
            response.put("status", "ACTIVE");
            
            return ResponseEntity.ok(new ApiResponse(true, "Active meal plan retrieved", response));
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponse(true, "No active meal plan", null));
        }
    }
    
    // 9. API Complete Meal As Planned (log meal from plan with quantity = 1)
    @PostMapping("/log/complete")
    public ResponseEntity<ApiResponse> completeMealAsPlanned(
            @RequestBody Map<String, String> request,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        String mealIdStr = request.get("mealId"); // Get mealId from request
        
        try {
            // Parse mealId
            UUID mealId;
            try {
                mealId = UUID.fromString(mealIdStr);
            } catch (Exception e) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Invalid meal ID format", null));
            }
            
            // Get meal from database
            Meal meal = mealRepository.findById(mealId)
                .orElse(null);
            
            if (meal == null) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Meal not found", null));
            }
            
            // Create diet log with quantity = 1 (as planned)
            DietLog log = new DietLog();
            log.setUserId(userId);
            log.setMeal(meal);
            log.setMealName(meal.getName());
            log.setQuantity(1.0);
            log.setDate(LocalDate.now());
            log.setTotalCalories(meal.getCalories());
            log.setTotalProtein(meal.getProtein());
            log.setTotalCarbs(meal.getCarbs());
            log.setTotalFat(meal.getFat());
            log.setTotalFiber(meal.getFiber());
            
            DietLog saved = dietLogRepository.save(log);
            
            return ResponseEntity.ok(new ApiResponse(true, "Meal logged as planned", saved));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(false, "Error logging meal: " + e.getMessage(), null));
        }
    }
}
