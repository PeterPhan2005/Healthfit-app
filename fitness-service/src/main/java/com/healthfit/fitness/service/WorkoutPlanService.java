package com.healthfit.fitness.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfit.common.dto.ApiResponse;
import com.healthfit.fitness.client.UserServiceClient;
import com.healthfit.fitness.dto.GenerateWorkoutPlanRequest;
import com.healthfit.fitness.dto.SkeletonSlot;
import com.healthfit.fitness.dto.UserProfileResponse;
import com.healthfit.fitness.dto.WorkoutPlanResponse;
import com.healthfit.fitness.entity.*;
import com.healthfit.fitness.mapper.UserProfileMapper;
import com.healthfit.fitness.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkoutPlanService {
    
    private final WorkoutPlanRepository planRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final SessionExerciseRepository sessionExerciseRepository;
    private final ExerciseRepository exerciseRepository;
    private final ObjectMapper objectMapper;
    private final SkeletonGeneratorService skeletonGenerator;
    private final UserServiceClient userServiceClient; // ✅ NEW: Feign Client
    private final UserProfileMapper userProfileMapper; // ✅ NEW: Mapper
    
    // Constants
    private static final int DEFAULT_WEEKS = 4;
    private static final Map<String, Integer> EXERCISES_PER_SESSION = Map.of(
        "BEGINNER", 3,
        "INTERMEDIATE", 5,
        "ADVANCED", 7
    );
    
    /**
     * Generate 4-week workout plan
     */
    @Transactional
    public WorkoutPlanResponse generateWorkoutPlan(String userId, GenerateWorkoutPlanRequest request) {
        log.info("Generating 4-week workout plan for user: {}", userId);
        
        // ✅ NEW: Get user profile from User Service and fill missing data
        try {
            ApiResponse<UserProfileResponse> userResponse = userServiceClient.getUserProfile(userId);
            
            if (userResponse.isSuccess() && userResponse.getData() != null) {
                UserProfileResponse userProfile = userResponse.getData();
                log.info("Fetched user profile: activityLevel={}, trainingLocation={}, injuries={}", 
                    userProfile.getActivityLevel(), userProfile.getTrainingLocation(), userProfile.getInjuries());
                
                // Fill experienceLevel from activityLevel if not provided
                if (request.getExperienceLevel() == null || request.getExperienceLevel().isEmpty()) {
                    String experienceLevel = userProfileMapper.mapActivityLevelToExperienceLevel(
                        userProfile.getActivityLevel()
                    );
                    request.setExperienceLevel(experienceLevel);
                    log.info("Mapped activityLevel '{}' to experienceLevel '{}'", 
                        userProfile.getActivityLevel(), experienceLevel);
                }
                
                // Fill equipmentAvailable from trainingLocation if not provided
                if (request.getEquipmentAvailable() == null || request.getEquipmentAvailable().isEmpty()) {
                    List<String> equipment = userProfileMapper.mapTrainingLocationToEquipment(
                        userProfile.getTrainingLocation()
                    );
                    request.setEquipmentAvailable(equipment);
                    log.info("Mapped trainingLocation '{}' to equipment {}", 
                        userProfile.getTrainingLocation(), equipment);
                }
                
                // Fill injuredBodyParts from injuries if not provided
                if (request.getInjuredBodyParts() == null || request.getInjuredBodyParts().isEmpty()) {
                    List<String> injuries = userProfileMapper.mapInjuries(userProfile.getInjuries());
                    request.setInjuredBodyParts(injuries);
                    log.info("Mapped injuries {} to injuredBodyParts {}", 
                        userProfile.getInjuries(), injuries);
                }
            } else {
                log.warn("Could not fetch user profile, using request data only");
            }
        } catch (Exception e) {
            log.error("Error fetching user profile: {}", e.getMessage());
            log.warn("Continuing with request data only");
        }
        
        // Validate required fields after mapping
        if (request.getExperienceLevel() == null || request.getExperienceLevel().isEmpty()) {
            throw new RuntimeException("Experience level is required");
        }
        
        // 1. Deactivate old plans
        deactivateOldPlans(userId);
        
        // 2. Filter available exercises based on request
        List<Exercise> availableExercises = filterExercises(request);
        
        if (availableExercises.isEmpty()) {
            throw new RuntimeException("No exercises available with the given filters");
        }
        
        log.info("Available exercises after filtering: {}", availableExercises.size());
        
        // 3. Get exercises per session based on experience level
        int exercisesPerSession = EXERCISES_PER_SESSION.getOrDefault(
            request.getExperienceLevel(), 5
        );
        
        if (availableExercises.size() < exercisesPerSession) {
            log.warn("Not enough exercises. Required: {}, Available: {}", 
                exercisesPerSession, availableExercises.size());
            exercisesPerSession = availableExercises.size();
        }
        
        // 4. Create workout plan
        // ✅ Get goal from User Service if not provided in request
        String goalType = request.getGoalType();
        if (goalType == null || goalType.isEmpty()) {
            try {
                ApiResponse<UserProfileResponse> userResponse = userServiceClient.getUserProfile(userId);
                if (userResponse.isSuccess() && userResponse.getData() != null) {
                    goalType = userResponse.getData().getGoal();
                    log.info("Using goal from User Service: {}", goalType);
                }
            } catch (Exception e) {
                log.warn("Could not fetch goal from User Service: {}", e.getMessage());
            }
        }
        
        WorkoutPlan plan = WorkoutPlan.builder()
            .userId(userId)
            .weeksDuration(DEFAULT_WEEKS)
            .goal(goalType) // ✅ Save goal from User Service or request
            .startDate(LocalDate.now())
            .isActive(true)
            .build();
        
        plan = planRepository.save(plan);
        log.info("Created workout plan: {}", plan.getId());
        
        // 5. ✅ NEW: Get workout days from skeleton (based on experience level)
        List<String> workoutDays = skeletonGenerator.getDefaultWorkoutDays(request.getExperienceLevel());
        log.info("Workout days for {}: {} ({} days/week)", 
            request.getExperienceLevel(), workoutDays, workoutDays.size());
        
        // 6. Generate sessions for all 4 weeks (based on experienceLevel only)
        // NOTE: Goal is saved in plan but NOT used for workout structure
        generateAllWeeksSessions(plan, workoutDays, availableExercises, exercisesPerSession, 
            request.getExperienceLevel());
        
        log.info("Successfully generated 4-week plan with {} sessions per week", 
            workoutDays.size());
        
        return buildWorkoutPlanResponse(plan);
    }
    
    /**
     * Filter exercises based on request conditions
     */
    private List<Exercise> filterExercises(GenerateWorkoutPlanRequest request) {
        List<Exercise> allExercises = exerciseRepository.findAll();
        
        log.info("Total exercises in database: {}", allExercises.size());
        log.info("Filter criteria - Goal: {}, Equipment: {}, Level: {}", 
            request.getGoalType(), request.getEquipmentAvailable(), request.getExperienceLevel());
        
        List<Exercise> filtered = allExercises.stream()
            // ✅ REMOVED: matchesGoal - Goal only used for skeleton structure selection
            // ✅ REMOVED: matchesFocusMuscles - Skeleton decides muscle groups
            .filter(exercise -> {
                boolean matches = matchesEquipment(exercise, request.getEquipmentAvailable());
                if (!matches) log.debug("Exercise {} filtered by equipment: {}", exercise.getName(), exercise.getRequiredEquipment());
                return matches;
            })
            .filter(exercise -> {
                boolean matches = matchesExperienceLevel(exercise, request.getExperienceLevel());
                if (!matches) log.debug("Exercise {} filtered by level", exercise.getName());
                return matches;
            })
            .filter(exercise -> {
                boolean hasConflict = hasInjuryConflict(exercise, request.getInjuredBodyParts());
                if (hasConflict) log.debug("Exercise {} filtered by injury", exercise.getName());
                return !hasConflict;
            })
            .collect(Collectors.toList());
        
        log.info("Exercises after filtering: {}", filtered.size());
        return filtered;
    }
    
    // ✅ REMOVED: matchesGoal() - Goal only used for skeleton structure selection
    // ✅ REMOVED: matchesFocusMuscles() - Skeleton decides muscle groups based on level + goal
    
    /**
     * Check if exercise matches available equipment
     */
    private boolean matchesEquipment(Exercise exercise, List<String> availableEquipment) {
        // Check if user has all equipment
        if (availableEquipment != null && availableEquipment.contains("ALL")) {
            return true; // User has all equipment
        }
        
        String requiredEquipmentJson = exercise.getRequiredEquipment();
        
        // If exercise has no equipment field (null or empty string), it's bodyweight
        if (requiredEquipmentJson == null || requiredEquipmentJson.trim().isEmpty()) {
            return true; // No equipment required (bodyweight exercises)
        }
        
        try {
            List<String> requiredEquipment = objectMapper.readValue(
                requiredEquipmentJson, 
                new TypeReference<List<String>>() {}
            );
            
            // If exercise requires no equipment (empty JSON array []), it's bodyweight
            if (requiredEquipment.isEmpty()) {
                return true; // Bodyweight exercise - always OK
            }
            
            // Exercise requires equipment - check if user has it
            if (availableEquipment == null || availableEquipment.isEmpty()) {
                return false; // User has no equipment but exercise needs some
            }
            
            // All required equipment must be available
            return availableEquipment.containsAll(requiredEquipment);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse required equipment: {}", requiredEquipmentJson, e);
            return false;
        }
    }
    
    /**
     * Check if exercise matches experience level
     */
    private boolean matchesExperienceLevel(Exercise exercise, String experienceLevel) {
        Exercise.DifficultyLevel exerciseDifficulty = exercise.getDifficultyLevel();
        
        return switch (experienceLevel) {
            case "BEGINNER" -> exerciseDifficulty == Exercise.DifficultyLevel.BEGINNER;
            case "INTERMEDIATE" -> exerciseDifficulty == Exercise.DifficultyLevel.BEGINNER ||
                                   exerciseDifficulty == Exercise.DifficultyLevel.INTERMEDIATE;
            case "ADVANCED" -> true; // Advanced users can do all exercises
            default -> true;
        };
    }
    
    /**
     * Check if exercise has injury conflict
     */
    private boolean hasInjuryConflict(Exercise exercise, List<String> injuredBodyParts) {
        if (injuredBodyParts == null || injuredBodyParts.isEmpty()) {
            return false; // No injuries
        }
        
        String avoidIfInjuredJson = exercise.getAvoidIfInjured();
        if (avoidIfInjuredJson == null || avoidIfInjuredJson.trim().isEmpty()) {
            return false; // No contraindications
        }
        
        try {
            List<String> contraindications = objectMapper.readValue(
                avoidIfInjuredJson,
                new TypeReference<List<String>>() {}
            );
            
            // If any contraindication matches user's injury, avoid this exercise
            return contraindications.stream()
                .anyMatch(injuredBodyParts::contains);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse avoid if injured: {}", avoidIfInjuredJson, e);
            return false;
        }
    }
    
    /**
     * Generate sessions for all 4 weeks with proper session dates
     * Sessions before today are marked as FAILED, from today onwards as PENDING
     */
    private void generateAllWeeksSessions(
            WorkoutPlan plan,
            List<String> availableDays,
            List<Exercise> availableExercises,
            int exercisesPerSession,
            String experienceLevel) {  // ✅ Only experienceLevel needed (goal not used)
        
        LocalDate today = LocalDate.now();
        DayOfWeek currentDayOfWeek = today.getDayOfWeek();
        
        // Tìm ngày đầu tuần (Monday) của tuần hiện tại
        LocalDate startOfCurrentWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        
        log.info("Generating 4-week plan starting from week of: {} (Today: {})", startOfCurrentWeek, today);
        
        // Generate Week 1 (master template) với session dates
        List<WorkoutSession> week1Sessions = generateWeekSessions(
            plan.getId(), 1, availableDays, availableExercises, exercisesPerSession, 
            startOfCurrentWeek, today, experienceLevel
        );
        
        // Clone Week 1 to Weeks 2-4 with progressive overload và session dates
        for (int week = 2; week <= DEFAULT_WEEKS; week++) {
            LocalDate weekStart = startOfCurrentWeek.plusWeeks(week - 1);
            cloneWeekWithProgression(week1Sessions, week, weekStart, today);
        }
    }
    
    /**
     * Generate sessions for one week with balanced exercise types and variety
     * Mark sessions before today as FAILED, from today onwards as PENDING
     */
    private List<WorkoutSession> generateWeekSessions(
            Long planId,
            int weekNumber,
            List<String> availableDays,
            List<Exercise> availableExercises,
            int exercisesPerSession,
            LocalDate weekStart,
            LocalDate today,
            String experienceLevel) {  // ✅ Only experienceLevel needed
        
        List<WorkoutSession> sessions = new ArrayList<>();
        
        // Balance Exercise Types (COMPOUND → ISOLATION → CARDIO)
        List<Exercise> orderedExercises = balanceExerciseTypes(availableExercises);
        log.info("Ordered {} exercises by type for Week {}", orderedExercises.size(), weekNumber);
        
        // Create a working pool (will be modified as we pick exercises)
        List<Exercise> workingPool = new ArrayList<>(orderedExercises);
        
        for (int dayIndex = 0; dayIndex < availableDays.size(); dayIndex++) {
            String dayName = availableDays.get(dayIndex);
            
            // ✅ Generate skeleton cho ngày này (based on experienceLevel and dayIndex only)
            // NOTE: Goal is NOT used - all goals have same workout structure
            List<SkeletonSlot> skeleton = skeletonGenerator.generateSkeleton(
                experienceLevel, dayIndex
            );
            log.info("Generated skeleton for day {} ({}): {} slots", 
                dayIndex, dayName, skeleton.size());
            
            // ✅ NEW: Match exercises theo skeleton với fallback logic
            List<Exercise> sessionExercises = new ArrayList<>();
            int exactMatches = 0;
            int alternativeMatches = 0;
            int cardioFallbacks = 0;
            int skippedSlots = 0;
            
            // ✅ NEW: Track exercises used in this week to avoid duplication
            Set<Long> usedExerciseIdsThisWeek = new HashSet<>();
            if (dayIndex > 0) {
                // Collect exercises from previous days in this week
                for (int prevDay = 0; prevDay < dayIndex; prevDay++) {
                    // This is a simplified approach - in production you'd query from DB
                    // For now, we'll just track within the current generation loop
                }
            }
            
            for (SkeletonSlot slot : skeleton) {
                Exercise matched = matchExerciseForSlot(slot, workingPool, usedExerciseIdsThisWeek);
                
                if (matched != null) {
                    sessionExercises.add(matched);
                    usedExerciseIdsThisWeek.add(matched.getId()); // Track for this week
                    workingPool.remove(matched); // Remove để tránh trùng lặp trong cùng buổi
                    
                    // Track match type dựa trên log message
                    if (matched.getPrimaryMuscleGroup().name().equals(slot.getTargetMuscleGroup())) {
                        exactMatches++;
                    } else if (matched.getExerciseType().name().equals("CARDIO")) {
                        cardioFallbacks++;
                    } else {
                        alternativeMatches++;
                    }
                } else {
                    skippedSlots++;
                }
            }
            
            // Log summary
            log.info("📊 Session {} summary: {} exercises (exact: {}, alternative: {}, cardio: {}, skipped: {})", 
                dayName, sessionExercises.size(), exactMatches, alternativeMatches, cardioFallbacks, skippedSlots);
            
            // ✅ FIX: Chỉ lấy thêm bài nếu KHÔNG PHẢI CARDIO day
            // CARDIO day chỉ có 1 bài CARDIO duy nhất
            boolean isCardioDay = sessionExercises.stream()
                .anyMatch(ex -> ex.getExerciseType() == Exercise.ExerciseType.CARDIO);
            
            if (!isCardioDay) {
                // Nếu không đủ bài (skeleton yêu cầu nhiều hơn pool)
                // → Lấy thêm từ pool bất kỳ
                while (sessionExercises.size() < exercisesPerSession && !workingPool.isEmpty()) {
                    sessionExercises.add(workingPool.remove(0));
                }
            }
            
            // Reset pool cho ngày tiếp theo (re-shuffle để tạo đa dạng)
            if (dayIndex < availableDays.size() - 1) {
                workingPool = new ArrayList<>(balanceExerciseTypes(availableExercises));
            }
            
            // Tính session date cụ thể
            DayOfWeek targetDayOfWeek = DayOfWeek.valueOf(dayName);
            LocalDate sessionDate = weekStart.with(java.time.temporal.TemporalAdjusters.nextOrSame(targetDayOfWeek));
            
            // Create workout session
            WorkoutSession session = WorkoutSession.builder()
                .workoutPlanId(planId)
                .weekNumber(weekNumber)
                .dayOfWeek(WorkoutSession.DayOfWeek.valueOf(dayName))
                .sessionDate(sessionDate) // ✅ Thêm session date
                .sessionOrder(dayIndex + 1)
                .estimatedDurationMinutes(estimateDuration(sessionExercises))
                .build();
            
            session = sessionRepository.save(session);
            sessions.add(session);
            
            log.debug("Created session for Week {}, {}, Date: {}", weekNumber, dayName, sessionDate);
            
            // Add exercises to session with completion status based on date
            for (int i = 0; i < sessionExercises.size(); i++) {
                Exercise exercise = sessionExercises.get(i);
                
                // Determine completion status based on session date
                SessionExercise.CompletionStatus status = sessionDate.isBefore(today) 
                    ? SessionExercise.CompletionStatus.FAILED 
                    : SessionExercise.CompletionStatus.PENDING;
                
                SessionExercise sessionExercise = createBaseSessionExercise(
                    session.getId(),
                    exercise,
                    i + 1,
                    status
                );
                
                sessionExerciseRepository.save(sessionExercise);
            }
            
            log.info("Created session for Week {}, Day {} with {} exercises (types: {})", 
                weekNumber, dayName, sessionExercises.size(), 
                sessionExercises.stream()
                    .map(e -> e.getExerciseType().name())
                    .collect(Collectors.joining(", ")));
        }
        
        return sessions;
    }
    
    /**
     * ✅ NEW: Match exercise for skeleton slot với fallback logic
     * Priority 1: Exact match (muscle + type) + not used this week
     * Priority 2: Exact match (muscle + type) even if used
     * Priority 3: Alternative muscle (same type)
     * Priority 4: Cardio (nếu không có gì)
     * Priority 5: Skip slot
     */
    private Exercise matchExerciseForSlot(SkeletonSlot slot, List<Exercise> pool, Set<Long> usedExerciseIds) {
        // Priority 1: Exact match + not used this week
        Optional<Exercise> exactMatchUnused = pool.stream()
            .filter(ex -> !usedExerciseIds.contains(ex.getId())) // NEW: Prefer unused
            .filter(ex -> ex.getPrimaryMuscleGroup().name().equals(slot.getTargetMuscleGroup()))
            .filter(ex -> ex.getExerciseType().name().equals(slot.getExerciseType()))
            .findFirst();
        
        if (exactMatchUnused.isPresent()) {
            log.debug("✅ Exact match (unused) for slot '{}': {} (muscle: {}, type: {})", 
                slot.getSlotName(), exactMatchUnused.get().getName(), 
                slot.getTargetMuscleGroup(), slot.getExerciseType());
            return exactMatchUnused.get();
        }
        
        // Priority 2: Exact match (even if used - fallback)
        Optional<Exercise> exactMatch = pool.stream()
            .filter(ex -> ex.getPrimaryMuscleGroup().name().equals(slot.getTargetMuscleGroup()))
            .filter(ex -> ex.getExerciseType().name().equals(slot.getExerciseType()))
            .findFirst();
        
        if (exactMatch.isPresent()) {
            log.debug("✅ Exact match for slot '{}': {} (muscle: {}, type: {})", 
                slot.getSlotName(), exactMatch.get().getName(), 
                slot.getTargetMuscleGroup(), slot.getExerciseType());
            return exactMatch.get();
        }
        
        // Priority 3: Alternative muscle (same type) + not used
        String alternativeMuscle = getAlternativeMuscle(slot.getTargetMuscleGroup());
        if (alternativeMuscle != null) {
            Optional<Exercise> alternativeMatchUnused = pool.stream()
                .filter(ex -> !usedExerciseIds.contains(ex.getId())) // Prefer unused
                .filter(ex -> ex.getPrimaryMuscleGroup().name().equals(alternativeMuscle))
                .filter(ex -> ex.getExerciseType().name().equals(slot.getExerciseType()))
                .findFirst();
            
            if (alternativeMatchUnused.isPresent()) {
                log.info("🔄 Alternative match (unused) for slot '{}': {} (replaced {} with {}, type: {})", 
                    slot.getSlotName(), alternativeMatchUnused.get().getName(),
                    slot.getTargetMuscleGroup(), alternativeMuscle, slot.getExerciseType());
                return alternativeMatchUnused.get();
            }
            
            // Try alternative even if used
            Optional<Exercise> alternativeMatch = pool.stream()
                .filter(ex -> ex.getPrimaryMuscleGroup().name().equals(alternativeMuscle))
                .filter(ex -> ex.getExerciseType().name().equals(slot.getExerciseType()))
                .findFirst();
            
            if (alternativeMatch.isPresent()) {
                log.info("🔄 Alternative match for slot '{}': {} (replaced {} with {}, type: {})", 
                    slot.getSlotName(), alternativeMatch.get().getName(),
                    slot.getTargetMuscleGroup(), alternativeMuscle, slot.getExerciseType());
                return alternativeMatch.get();
            }
        }
        
        // Priority 4: Try ANY muscle group with same type (last resort before skipping)
        Optional<Exercise> anyMatchSameType = pool.stream()
            .filter(ex -> !usedExerciseIds.contains(ex.getId()))
            .filter(ex -> ex.getExerciseType().name().equals(slot.getExerciseType()))
            .findFirst();
        
        if (anyMatchSameType.isPresent()) {
            log.info("🔀 Any muscle match for slot '{}': {} (type: {}, muscle: {})", 
                slot.getSlotName(), anyMatchSameType.get().getName(),
                slot.getExerciseType(), anyMatchSameType.get().getPrimaryMuscleGroup());
            return anyMatchSameType.get();
        }
        
        // Priority 5: Skip slot (NO CARDIO FALLBACK!)
        log.warn("⚠️ Cannot find any exercise for slot '{}' (muscle: {}, type: {}). Skipping.", 
            slot.getSlotName(), slot.getTargetMuscleGroup(), slot.getExerciseType());
        return null;
    }
    
    /**
     * Get alternative muscle group when primary muscle is not available
     * Logic: Choose opposite or unrelated muscle group
     * Returns multiple alternatives in priority order
     */
    private String getAlternativeMuscle(String targetMuscle) {
        return switch (targetMuscle) {
            case "LEGS" -> "GLUTES";      // Legs → Glutes (related)
            case "GLUTES" -> "LEGS";      // Glutes → Legs (related)
            case "CHEST" -> "SHOULDERS";  // Chest → Shoulders (push muscles)
            case "BACK" -> "ARMS";        // Back → Arms (pull muscles)
            case "SHOULDERS" -> "CHEST";  // Shoulders → Chest (push muscles)
            case "ARMS" -> "SHOULDERS";   // Arms → Shoulders (upper body)
            case "ABS" -> "BACK";         // Abs → Back (core)
            case "CARDIO" -> null;        // No alternative for cardio
            case "FULL_BODY" -> null;     // No alternative for full body
            default -> "ABS";             // Default fallback: ABS (everyone can do)
        };
    }
    
    /**
     * Balance exercise types: COMPOUND first, then ISOLATION, then CARDIO
     * Shuffle within each type for variety
     */
    private List<Exercise> balanceExerciseTypes(List<Exercise> exercises) {
        // Group exercises by type
        Map<Exercise.ExerciseType, List<Exercise>> exercisesByType = exercises.stream()
            .collect(Collectors.groupingBy(Exercise::getExerciseType));
        
        // Shuffle each group for variety
        exercisesByType.values().forEach(Collections::shuffle);
        
        // Concat in order: COMPOUND → ISOLATION → CARDIO → others
        List<Exercise> orderedExercises = new ArrayList<>();
        
        // Add COMPOUND exercises first (most important)
        if (exercisesByType.containsKey(Exercise.ExerciseType.COMPOUND)) {
            orderedExercises.addAll(exercisesByType.get(Exercise.ExerciseType.COMPOUND));
        }
        
        // Add ISOLATION exercises second
        if (exercisesByType.containsKey(Exercise.ExerciseType.ISOLATION)) {
            orderedExercises.addAll(exercisesByType.get(Exercise.ExerciseType.ISOLATION));
        }
        
        // Add CARDIO exercises third
        if (exercisesByType.containsKey(Exercise.ExerciseType.CARDIO)) {
            orderedExercises.addAll(exercisesByType.get(Exercise.ExerciseType.CARDIO));
        }
        
        // Add any other types (FLEXIBILITY, PLYOMETRIC, etc.)
        for (Map.Entry<Exercise.ExerciseType, List<Exercise>> entry : exercisesByType.entrySet()) {
            Exercise.ExerciseType type = entry.getKey();
            if (type != Exercise.ExerciseType.COMPOUND && 
                type != Exercise.ExerciseType.ISOLATION && 
                type != Exercise.ExerciseType.CARDIO) {
                orderedExercises.addAll(entry.getValue());
            }
        }
        
        log.debug("Balanced exercise types: COMPOUND={}, ISOLATION={}, CARDIO={}, Others={}", 
            exercisesByType.getOrDefault(Exercise.ExerciseType.COMPOUND, Collections.emptyList()).size(),
            exercisesByType.getOrDefault(Exercise.ExerciseType.ISOLATION, Collections.emptyList()).size(),
            exercisesByType.getOrDefault(Exercise.ExerciseType.CARDIO, Collections.emptyList()).size(),
            orderedExercises.size() - 
                exercisesByType.getOrDefault(Exercise.ExerciseType.COMPOUND, Collections.emptyList()).size() -
                exercisesByType.getOrDefault(Exercise.ExerciseType.ISOLATION, Collections.emptyList()).size() -
                exercisesByType.getOrDefault(Exercise.ExerciseType.CARDIO, Collections.emptyList()).size()
        );
        
        return orderedExercises;
    }
    
    /**
     * Create base session exercise (Week 1 baseline) with calories calculation
     */
    private SessionExercise createBaseSessionExercise(
            Long sessionId,
            Exercise exercise,
            int order,
            SessionExercise.CompletionStatus status) {
        
        SessionExercise.SessionExerciseBuilder builder = SessionExercise.builder()
            .workoutSessionId(sessionId)
            .exerciseId(exercise.getId())
            .exerciseOrder(order)
            .completionStatus(status);
        
        int caloriesBurned = 0;
        
        // For CARDIO exercises
        if (exercise.getExerciseType() == Exercise.ExerciseType.CARDIO) {
            int duration = exercise.getRecommendedDurationMinutes() != null ? 
                exercise.getRecommendedDurationMinutes() : 20;
            
            builder.durationMinutes(duration);
            builder.distanceKm(exercise.getRecommendedDistanceKm());
            builder.targetPace(exercise.getRecommendedPace());
            
            // Calculate calories for cardio using database value
            if (exercise.getCaloriesPerMinute() != null) {
                caloriesBurned = (int) Math.ceil(duration * exercise.getCaloriesPerMinute().doubleValue());
            } else {
                // Fallback: ~9 calories per minute
                caloriesBurned = duration * 9;
            }
        } 
        // For STRENGTH exercises - NEW LOGIC based on duration + METs + intensity
        else {
            int sets = exercise.getRecommendedSets() != null ? exercise.getRecommendedSets() : 3;
            int reps = exercise.getRecommendedRepsMin() != null ? exercise.getRecommendedRepsMin() : 8;
            int restSeconds = exercise.getRestSeconds() != null ? exercise.getRestSeconds() : 60;
            
            builder.sets(sets);
            builder.reps(reps);
            builder.weightKg(exercise.getRecommendedWeightKg());
            builder.restSeconds(restSeconds);
            
            // --- NEW CALORIE CALCULATION LOGIC (Duration * METs * Intensity) ---
            // 1. Calculate total active duration (Work + Rest + Setup)
            // Setup time: 60s to account for getting weights, adjusting equipment
            int secondsPerRep = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 4 : 3;
            int workTimeSeconds = sets * reps * secondsPerRep;
            int totalActiveRestSeconds = (restSeconds * sets) + 60; // Rest + 1 min setup
            double totalDurationMinutes = (workTimeSeconds + totalActiveRestSeconds) / 60.0;
            
            // 2. Select METs value (Gross Calories - includes BMR)
            // Compound: 6.0 - 7.0 | Isolation: 4.0 - 5.0
            double metValue = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 7.0 : 4.5;
            
            // 3. Intensity factor (Weight Factor)
            double intensityFactor = 1.0;
            BigDecimal weight = exercise.getRecommendedWeightKg();
            
            // If bodyweight compound (Push-ups, Pull-ups) -> High intensity (1.25)
            if (weight == null && exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND) {
                intensityFactor = 1.25;
            } 
            // If exercise has weight -> Increase slightly based on logarithm of weight
            else if (weight != null && weight.doubleValue() > 0) {
                intensityFactor = 1.0 + Math.log10(1 + weight.doubleValue() / 40.0) * 0.5;
            }
            
            // 4. Calculate total calories
            caloriesBurned = (int) Math.ceil(totalDurationMinutes * metValue * intensityFactor);
            
            // Minimum 15 calories per exercise (avoid too small numbers like 5-6 cal)
            if (caloriesBurned < 15) caloriesBurned = 15;
        }
        
        builder.caloriesBurned(caloriesBurned);
        
        return builder.build();
    }
    
    /**
     * Clone week with progressive overload and session dates
     * Mark sessions before today as FAILED, from today onwards as PENDING
     */
    private void cloneWeekWithProgression(List<WorkoutSession> sourceSessions, int targetWeek, LocalDate weekStart, LocalDate today) {
        log.info("Cloning week to week {} with progression, week start: {}", targetWeek, weekStart);
        
        for (WorkoutSession sourceSession : sourceSessions) {
            // Tính session date cho tuần mới
            String dayName = sourceSession.getDayOfWeek().name();
            DayOfWeek targetDayOfWeek = DayOfWeek.valueOf(dayName);
            LocalDate sessionDate = weekStart.with(java.time.temporal.TemporalAdjusters.nextOrSame(targetDayOfWeek));
            
            // Clone session
            WorkoutSession newSession = WorkoutSession.builder()
                .workoutPlanId(sourceSession.getWorkoutPlanId())
                .weekNumber(targetWeek)
                .dayOfWeek(sourceSession.getDayOfWeek())
                .sessionDate(sessionDate) // ✅ Thêm session date
                .sessionOrder(sourceSession.getSessionOrder())
                .estimatedDurationMinutes(sourceSession.getEstimatedDurationMinutes())
                .build();
            
            newSession = sessionRepository.save(newSession);
            
            log.debug("Cloned session for Week {}, {}, Date: {}", targetWeek, dayName, sessionDate);
            
            // Determine completion status based on session date
            SessionExercise.CompletionStatus status = sessionDate.isBefore(today) 
                ? SessionExercise.CompletionStatus.FAILED 
                : SessionExercise.CompletionStatus.PENDING;
            
            // Clone exercises with progression
            List<SessionExercise> sourceExercises = sessionExerciseRepository
                .findByWorkoutSessionIdOrderByExerciseOrderAsc(sourceSession.getId());
            
            for (SessionExercise sourceExercise : sourceExercises) {
                SessionExercise newExercise = applyProgressiveOverload(
                    sourceExercise,
                    targetWeek,
                    newSession.getId(),
                    status
                );
                
                sessionExerciseRepository.save(newExercise);
            }
        }
    }
    
    /**
     * Apply progressive overload based on week number with calories calculation
     */
    private SessionExercise applyProgressiveOverload(
            SessionExercise baseExercise,
            int weekNumber,
            Long newSessionId,
            SessionExercise.CompletionStatus status) {
        
        Exercise exercise = exerciseRepository.findById(baseExercise.getExerciseId())
            .orElseThrow(() -> new RuntimeException("Exercise not found: " + baseExercise.getExerciseId()));
        
        SessionExercise.SessionExerciseBuilder builder = SessionExercise.builder()
            .workoutSessionId(newSessionId)
            .exerciseId(baseExercise.getExerciseId())
            .exerciseOrder(baseExercise.getExerciseOrder())
            .completionStatus(status);
        
        int caloriesBurned = 0;
        
        // For CARDIO exercises - increase duration by 10% per week
        if (exercise.getExerciseType() == Exercise.ExerciseType.CARDIO) {
            int baseDuration = baseExercise.getDurationMinutes() != null ? 
                baseExercise.getDurationMinutes() : 20;
            
            double multiplier = 1.0 + (weekNumber - 1) * 0.1; // 1.0, 1.1, 1.2, 1.3
            int newDuration = (int) (baseDuration * multiplier);
            
            // Cap at 60 minutes
            newDuration = Math.min(newDuration, 60);
            
            builder.durationMinutes(newDuration);
            builder.distanceKm(baseExercise.getDistanceKm());
            builder.targetPace(baseExercise.getTargetPace());
            
            // Calculate calories using database value
            if (exercise.getCaloriesPerMinute() != null) {
                caloriesBurned = (int) Math.ceil(newDuration * exercise.getCaloriesPerMinute().doubleValue());
            } else {
                // Fallback: ~9 calories per minute
                caloriesBurned = newDuration * 9;
            }
        } 
        // For STRENGTH exercises - progressive overload on weight (+2.5kg per week)
        else {
            int baseSets = baseExercise.getSets();
            int baseReps = baseExercise.getReps();
            BigDecimal baseWeight = baseExercise.getWeightKg();
            
            int maxReps = exercise.getRecommendedRepsMax() != null ? 
                exercise.getRecommendedRepsMax() : 12;
            int minReps = exercise.getRecommendedRepsMin() != null ?
                exercise.getRecommendedRepsMin() : 8;
            
            int newSets = baseSets;
            int newReps = baseReps;
            BigDecimal newWeight = baseWeight;
            
            // Progressive overload strategy: Increase reps (Week 1-3), then weight (Week 4)
            switch (weekNumber) {
                case 1 -> {
                    // Week 1: Min reps, base weight
                    newSets = baseSets;
                    newReps = minReps;
                    newWeight = baseWeight;
                }
                case 2 -> {
                    // Week 2: Mid reps, base weight
                    newSets = baseSets;
                    newReps = (minReps + maxReps) / 2;
                    newWeight = baseWeight;
                }
                case 3 -> {
                    // Week 3: Max reps (same weight)
                    newSets = baseSets;
                    newReps = maxReps;
                    newWeight = baseWeight;
                }
                case 4 -> {
                    // Week 4: Reset reps to min, increase weight by 2.5kg
                    newSets = baseSets;
                    newReps = minReps;
                    newWeight = baseWeight != null ? baseWeight.add(BigDecimal.valueOf(2.5)) : null;
                }
                default -> {
                    newSets = baseSets;
                    newReps = baseReps;
                    newWeight = baseWeight;
                }
            }
            
            builder.sets(newSets);
            builder.reps(newReps);
            builder.weightKg(newWeight);
            builder.restSeconds(exercise.getRestSeconds());
            
            // --- NEW CALORIE CALCULATION LOGIC (same as createBaseSessionExercise) ---
            int restSeconds = exercise.getRestSeconds() != null ? exercise.getRestSeconds() : 60;
            
            // 1. Calculate total active duration (Work + Rest + Setup)
            int secondsPerRep = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 4 : 3;
            int workTimeSeconds = newSets * newReps * secondsPerRep;
            int totalActiveRestSeconds = (restSeconds * newSets) + 60; // Rest + 1 min setup
            double totalDurationMinutes = (workTimeSeconds + totalActiveRestSeconds) / 60.0;
            
            // 2. Select METs value
            double metValue = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 7.0 : 4.5;
            
            // 3. Intensity factor based on weight
            double intensityFactor = 1.0;
            
            if (newWeight == null && exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND) {
                intensityFactor = 1.25; // Bodyweight compound
            } 
            else if (newWeight != null && newWeight.doubleValue() > 0) {
                intensityFactor = 1.0 + Math.log10(1 + newWeight.doubleValue() / 40.0) * 0.5;
            }
            
            // 4. Calculate total calories
            caloriesBurned = (int) Math.ceil(totalDurationMinutes * metValue * intensityFactor);
            
            // Minimum 15 calories per exercise
            if (caloriesBurned < 15) caloriesBurned = 15;
        }
        
        builder.caloriesBurned(caloriesBurned);
        
        return builder.build();
    }
    
    /**
     * Estimate workout duration
     */
    /**
     * Estimate workout duration based on exercises
     * Includes: Warm-up + Setup time + Execution time + Rest time
     */
    private int estimateDuration(List<Exercise> exercises) {
        int totalMinutes = 0;
        
        // 1. Add 5 minutes warm-up at the beginning
        totalMinutes += 5;
        
        for (Exercise exercise : exercises) {
            if (exercise.getExerciseType() == Exercise.ExerciseType.CARDIO) {
                // Cardio: just the duration
                int duration = exercise.getRecommendedDurationMinutes() != null ? 
                    exercise.getRecommendedDurationMinutes() : 20;
                totalMinutes += duration;
            } else {
                // Strength exercises
                int sets = exercise.getRecommendedSets() != null ? exercise.getRecommendedSets() : 3;
                int reps = exercise.getRecommendedRepsMin() != null ? exercise.getRecommendedRepsMin() : 8;
                int restSeconds = exercise.getRestSeconds() != null ? exercise.getRestSeconds() : 60;
                
                // Time under tension: 4s/rep for compound (includes eccentric), 3s/rep for isolation
                int secondsPerRep = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 4 : 3;
                
                // Total work time for this exercise
                int workTimeSeconds = sets * reps * secondsPerRep;
                
                // Total rest time (including rest after last set for recovery)
                int totalRestSeconds = restSeconds * sets;
                
                // Setup time: Get weights, adjust bench, etc. (average 1 minute per exercise)
                int setupTimeSeconds = 60;
                
                // Total time for this exercise
                int exerciseTotalSeconds = workTimeSeconds + totalRestSeconds + setupTimeSeconds;
                
                // Convert to minutes (round up)
                int exerciseMinutes = (int) Math.ceil(exerciseTotalSeconds / 60.0);
                totalMinutes += exerciseMinutes;
            }
        }
        
        return totalMinutes;
    }
    
    // ✅ REMOVED: getDefaultDays() - Now using skeletonGenerator.getDefaultWorkoutDays()
    
    /**
     * Deactivate old plans for user
     */
    private void deactivateOldPlans(String userId) {
        List<WorkoutPlan> oldPlans = planRepository.findByUserIdAndIsActiveTrueOrderByCreatedAtDesc(userId);
        
        for (WorkoutPlan plan : oldPlans) {
            plan.setIsActive(false);
            planRepository.save(plan);
        }
        
        log.info("Deactivated {} old plans for user {}", oldPlans.size(), userId);
    }
    
    /**
     * Get all workout plans for user
     */
    public List<WorkoutPlanResponse> getUserWorkoutPlans(String userId) {
        List<WorkoutPlan> plans = planRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return plans.stream()
            .map(this::buildWorkoutPlanResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Get active workout plan
     * Returns null if no active plan found (user hasn't generated one yet)
     */
    public WorkoutPlanResponse getActiveWorkoutPlan(String userId) {
        WorkoutPlan plan = planRepository.findByUserIdAndIsActiveTrue(userId)
            .orElse(null);
        
        if (plan == null) {
            log.info("No active workout plan found for user {}", userId);
            return null;
        }
        
        return buildWorkoutPlanResponse(plan);
    }
    
    /**
     * Get workout session by date
     * Returns the workout session for a specific date, or null if not found
     */
    public WorkoutPlanResponse.WorkoutSessionResponse getWorkoutSessionByDate(String userId, LocalDate date) {
        log.info("Getting workout session for user {} on date {}", userId, date);
        
        // Get active workout plan
        WorkoutPlan plan = planRepository.findByUserIdAndIsActiveTrue(userId)
            .orElse(null);
        
        if (plan == null) {
            log.warn("No active workout plan found for user {}", userId);
            return null;
        }
        
        // Find session with matching date
        List<WorkoutSession> sessions = sessionRepository
            .findByWorkoutPlanIdOrderByWeekNumberAscSessionOrderAsc(plan.getId());
        
        WorkoutSession session = sessions.stream()
            .filter(s -> s.getSessionDate() != null && s.getSessionDate().equals(date))
            .findFirst()
            .orElse(null);
        
        if (session == null) {
            log.info("No workout session found for date: {}", date);
            return null;
        }
        
        return buildSessionResponse(session);
    }
    
    /**
     * Get workout plan by ID
     */
    public WorkoutPlanResponse getWorkoutPlan(String userId, Long planId) {
        WorkoutPlan plan = planRepository.findByIdAndUserId(planId, userId)
            .orElseThrow(() -> new RuntimeException("Workout plan not found"));
        
        return buildWorkoutPlanResponse(plan);
    }
    
    /**
     * Activate workout plan
     */
    @Transactional
    public void activateWorkoutPlan(String userId, Long planId) {
        // Deactivate all plans
        deactivateOldPlans(userId);
        
        // Activate target plan
        WorkoutPlan plan = planRepository.findByIdAndUserId(planId, userId)
            .orElseThrow(() -> new RuntimeException("Workout plan not found"));
        
        plan.setIsActive(true);
        planRepository.save(plan);
        
        log.info("Activated workout plan {} for user {}", planId, userId);
    }
    
    /**
     * Delete workout plan
     */
    @Transactional
    public void deleteWorkoutPlan(String userId, Long planId) {
        WorkoutPlan plan = planRepository.findByIdAndUserId(planId, userId)
            .orElseThrow(() -> new RuntimeException("Workout plan not found"));
        
        // Delete all sessions and exercises
        List<WorkoutSession> sessions = sessionRepository
            .findByWorkoutPlanIdOrderByWeekNumberAscSessionOrderAsc(planId);
        
        for (WorkoutSession session : sessions) {
            sessionExerciseRepository.deleteByWorkoutSessionId(session.getId());
        }
        
        sessionRepository.deleteAll(sessions);
        planRepository.delete(plan);
        
        log.info("Deleted workout plan {} for user {}", planId, userId);
    }
    
    /**
     * Build workout plan response with full details
     */
    private WorkoutPlanResponse buildWorkoutPlanResponse(WorkoutPlan plan) {
        // Get all sessions for this plan
        List<WorkoutSession> sessions = sessionRepository
            .findByWorkoutPlanIdOrderByWeekNumberAscSessionOrderAsc(plan.getId());
        
        // Group sessions by week
        Map<Integer, List<WorkoutSession>> sessionsByWeek = sessions.stream()
            .collect(Collectors.groupingBy(WorkoutSession::getWeekNumber));
        
        // Build week responses
        List<WorkoutPlanResponse.WorkoutWeekResponse> weeks = new ArrayList<>();
        
        for (int weekNum = 1; weekNum <= plan.getWeeksDuration(); weekNum++) {
            List<WorkoutSession> weekSessions = sessionsByWeek.getOrDefault(weekNum, Collections.emptyList());
            
            List<WorkoutPlanResponse.WorkoutSessionResponse> sessionResponses = weekSessions.stream()
                .map(this::buildSessionResponse)
                .collect(Collectors.toList());
            
            weeks.add(WorkoutPlanResponse.WorkoutWeekResponse.builder()
                .weekNumber(weekNum)
                .sessions(sessionResponses)
                .build());
        }
        
        return WorkoutPlanResponse.builder()
            .id(plan.getId())
            .userId(plan.getUserId())
            .weeksDuration(plan.getWeeksDuration())
            .goal(plan.getGoal()) // ✅ Include goal in response
            .isActive(plan.getIsActive())
            .startDate(plan.getStartDate())
            .createdAt(plan.getCreatedAt())
            .weeks(weeks)
            .build();
    }
    
    /**
     * Build session response
     */
    private WorkoutPlanResponse.WorkoutSessionResponse buildSessionResponse(WorkoutSession session) {
        List<SessionExercise> exercises = sessionExerciseRepository
            .findByWorkoutSessionIdOrderByExerciseOrderAsc(session.getId());
        
        List<WorkoutPlanResponse.SessionExerciseResponse> exerciseResponses = exercises.stream()
            .map(this::buildExerciseResponse)
            .collect(Collectors.toList());
        
        // Tính tổng calories từ tất cả exercises
        int totalCalories = exercises.stream()
            .mapToInt(e -> e.getCaloriesBurned() != null ? e.getCaloriesBurned() : 0)
            .sum();
        
        return WorkoutPlanResponse.WorkoutSessionResponse.builder()
            .id(session.getId())
            .weekNumber(session.getWeekNumber())
            .dayOfWeek(session.getDayOfWeek().name())
            .sessionDate(session.getSessionDate()) // ✅ NEW
            .sessionOrder(session.getSessionOrder())
            .estimatedDurationMinutes(session.getEstimatedDurationMinutes())
            .totalCaloriesBurned(totalCalories) // ✅ NEW
            .exercises(exerciseResponses)
            .build();
    }
    
    /**
     * Build exercise response
     */
    private WorkoutPlanResponse.SessionExerciseResponse buildExerciseResponse(SessionExercise sessionExercise) {
        Exercise exercise = exerciseRepository.findById(sessionExercise.getExerciseId())
            .orElse(null);
        
        return WorkoutPlanResponse.SessionExerciseResponse.builder()
            .id(sessionExercise.getId())
            .exerciseId(sessionExercise.getExerciseId())
            .exerciseName(exercise != null ? exercise.getName() : "Unknown")
            .exerciseOrder(sessionExercise.getExerciseOrder())
            .exerciseType(exercise != null && exercise.getExerciseType() != null ? 
                exercise.getExerciseType().name() : null) // ✅ NEW
            .primaryMuscleGroup(exercise != null && exercise.getPrimaryMuscleGroup() != null ? 
                exercise.getPrimaryMuscleGroup().name() : null) // ✅ NEW
            .sets(sessionExercise.getSets())
            .reps(sessionExercise.getReps())
            .weightKg(sessionExercise.getWeightKg()) // ✅ NEW: Weight progression
            .restSeconds(sessionExercise.getRestSeconds()) // ✅ Rest time between sets
            .durationMinutes(sessionExercise.getDurationMinutes())
            .distanceKm(sessionExercise.getDistanceKm())
            .targetPace(sessionExercise.getTargetPace())
            .caloriesBurned(sessionExercise.getCaloriesBurned()) // ✅ NEW
            .completionStatus(sessionExercise.getCompletionStatus() != null ? 
                sessionExercise.getCompletionStatus().name() : "PENDING") // ✅ NEW
            .build();
    }
}
