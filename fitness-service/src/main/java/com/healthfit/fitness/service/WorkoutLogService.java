package com.healthfit.fitness.service;

import com.healthfit.fitness.dto.CreateWorkoutLogRequest;
import com.healthfit.fitness.dto.WorkoutLogResponse;
import com.healthfit.fitness.entity.Exercise;
import com.healthfit.fitness.entity.SessionExercise;
import com.healthfit.fitness.entity.WorkoutLog;
import com.healthfit.fitness.repository.ExerciseRepository;
import com.healthfit.fitness.repository.SessionExerciseRepository;
import com.healthfit.fitness.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkoutLogService {
    
    private final WorkoutLogRepository workoutLogRepository;
    private final SessionExerciseRepository sessionExerciseRepository;
    private final ExerciseRepository exerciseRepository;
    
    /**
     * API 1: Create workout log with manual entry
     * User nhập sets, reps, weight, duration
     * System tính calories burned
     */
    @Transactional
    public WorkoutLogResponse createWorkoutLog(CreateWorkoutLogRequest request) {
        log.info("Creating workout log for session exercise: {}", request.getSessionExerciseId());
        
        // 1. Validate session exercise exists
        SessionExercise sessionExercise = sessionExerciseRepository
            .findById(request.getSessionExerciseId())
            .orElseThrow(() -> new RuntimeException("Session exercise not found"));
        
        // 2. Check if log already exists (1:1 relationship)
        if (workoutLogRepository.existsBySessionExerciseId(request.getSessionExerciseId())) {
            throw new RuntimeException("Workout log already exists for this session exercise");
        }
        
        // 3. Get exercise info
        Exercise exercise = exerciseRepository.findById(sessionExercise.getExerciseId())
            .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        // 4. Calculate calories burned
        int caloriesBurned = calculateCaloriesBurned(
            exercise,
            request.getSets(),
            request.getReps(),
            request.getWeightKg(),
            request.getDurationMinutes()
        );
        
        // 5. Create workout log
        WorkoutLog workoutLog = WorkoutLog.builder()
            .sessionExerciseId(request.getSessionExerciseId())
            .sets(request.getSets())
            .reps(request.getReps())
            .weightKg(request.getWeightKg())
            .durationMinutes(request.getDurationMinutes())
            .distanceKm(request.getDistanceKm())
            .caloriesBurned(caloriesBurned)
            .notes(request.getNotes())
            .build();
        
        workoutLog = workoutLogRepository.save(workoutLog);
        
        // 6. Update session exercise status to COMPLETED
        sessionExercise.setCompletionStatus(SessionExercise.CompletionStatus.COMPLETED);
        sessionExerciseRepository.save(sessionExercise);
        
        log.info("Created workout log: {} with {} calories burned", workoutLog.getId(), caloriesBurned);
        
        return buildWorkoutLogResponse(workoutLog, exercise);
    }
    
    /**
     * API 2: Complete workout as planned (100%)
     * Copy data from SessionExercise to WorkoutLog
     * System tính calories burned
     */
    @Transactional
    public WorkoutLogResponse completeAsPlanned(Long sessionExerciseId) {
        log.info("Completing workout as planned for session exercise: {}", sessionExerciseId);
        
        // 1. Validate session exercise exists
        SessionExercise sessionExercise = sessionExerciseRepository
            .findById(sessionExerciseId)
            .orElseThrow(() -> new RuntimeException("Session exercise not found"));
        
        // 2. Check if log already exists
        if (workoutLogRepository.existsBySessionExerciseId(sessionExerciseId)) {
            throw new RuntimeException("Workout log already exists for this session exercise");
        }
        
        // 3. Get exercise info
        Exercise exercise = exerciseRepository.findById(sessionExercise.getExerciseId())
            .orElseThrow(() -> new RuntimeException("Exercise not found"));
        
        // 4. Copy data from SessionExercise (100% completion)
        WorkoutLog workoutLog = WorkoutLog.builder()
            .sessionExerciseId(sessionExerciseId)
            .sets(sessionExercise.getSets())
            .reps(sessionExercise.getReps())
            .weightKg(sessionExercise.getWeightKg())
            .durationMinutes(sessionExercise.getDurationMinutes())
            .distanceKm(sessionExercise.getDistanceKm())
            .caloriesBurned(sessionExercise.getCaloriesBurned()) // Use pre-calculated calories
            .notes("Completed as planned")
            .build();
        
        workoutLog = workoutLogRepository.save(workoutLog);
        
        // 5. Update session exercise status to COMPLETED
        sessionExercise.setCompletionStatus(SessionExercise.CompletionStatus.COMPLETED);
        sessionExerciseRepository.save(sessionExercise);
        
        log.info("Completed workout as planned: {} with {} calories burned", 
            workoutLog.getId(), workoutLog.getCaloriesBurned());
        
        return buildWorkoutLogResponse(workoutLog, exercise);
    }
    
    /**
     * Calculate calories burned (same logic as WorkoutPlanService)
     */
    private int calculateCaloriesBurned(
            Exercise exercise,
            Integer sets,
            Integer reps,
            BigDecimal weightKg,
            Integer durationMinutes) {
        
        int caloriesBurned = 0;
        
        // For CARDIO exercises
        if (exercise.getExerciseType() == Exercise.ExerciseType.CARDIO) {
            int duration = durationMinutes != null ? durationMinutes : 20;
            
            // Calculate calories for cardio using database value
            if (exercise.getCaloriesPerMinute() != null) {
                caloriesBurned = (int) Math.ceil(duration * exercise.getCaloriesPerMinute().doubleValue());
            } else {
                // Fallback: ~9 calories per minute
                caloriesBurned = duration * 9;
            }
        } 
        // For STRENGTH exercises
        else {
            int actualSets = sets != null ? sets : 3;
            int actualReps = reps != null ? reps : 8;
            
            // Calculate total active duration
            int secondsPerRep = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 4 : 3;
            int workTimeSeconds = actualSets * actualReps * secondsPerRep;
            int restSeconds = exercise.getRestSeconds() != null ? exercise.getRestSeconds() : 60;
            int totalActiveRestSeconds = (restSeconds * actualSets) + 60;
            double totalDurationMinutes = (workTimeSeconds + totalActiveRestSeconds) / 60.0;
            
            // Select METs value
            double metValue = exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND ? 7.0 : 4.5;
            
            // Intensity factor based on weight
            double intensityFactor = 1.0;
            
            if (weightKg == null && exercise.getExerciseType() == Exercise.ExerciseType.COMPOUND) {
                intensityFactor = 1.25; // Bodyweight compound
            } 
            else if (weightKg != null && weightKg.doubleValue() > 0) {
                intensityFactor = 1.0 + Math.log10(1 + weightKg.doubleValue() / 40.0) * 0.5;
            }
            
            // Calculate total calories
            caloriesBurned = (int) Math.ceil(totalDurationMinutes * metValue * intensityFactor);
            
            // Minimum 15 calories per exercise
            if (caloriesBurned < 15) caloriesBurned = 15;
        }
        
        return caloriesBurned;
    }
    
    /**
     * Get workout logs by date range with pagination
     */
    public java.util.Map<String, Object> getWorkoutLogsByDateRangeWithPagination(
            String userId, 
            java.time.LocalDate startDate, 
            java.time.LocalDate endDate,
            int page,
            int size) {
        
        log.info("Getting workout logs for user {} from {} to {}, page {}, size {}", 
                userId, startDate, endDate, page, size);
        
        // If no date range specified, get all logs
        LocalDateTime startDateTime = (startDate != null) ? startDate.atStartOfDay() : LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime endDateTime = (endDate != null) ? endDate.atTime(23, 59, 59) : LocalDateTime.now();
        
        // Get all logs for user in date range (sorted by most recent first)
        List<WorkoutLog> allLogs = workoutLogRepository.findByUserIdAndLoggedAtBetween(userId, startDateTime, endDateTime);
        // Sort by loggedAt descending (most recent first)
        allLogs.sort((a, b) -> b.getLoggedAt().compareTo(a.getLoggedAt()));
        
        // Calculate pagination
        int totalElements = allLogs.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);
        
        // Get paginated subset
        List<WorkoutLog> paginatedLogs = (fromIndex < totalElements) 
                ? allLogs.subList(fromIndex, toIndex) 
                : java.util.Collections.emptyList();
        
        // Map to response DTOs
        List<WorkoutLogResponse> content = paginatedLogs.stream()
            .map(log -> {
                Exercise exercise = exerciseRepository.findById(
                    sessionExerciseRepository.findById(log.getSessionExerciseId())
                        .orElseThrow(() -> new RuntimeException("Session exercise not found"))
                        .getExerciseId()
                ).orElseThrow(() -> new RuntimeException("Exercise not found"));
                
                return buildWorkoutLogResponse(log, exercise);
            })
            .toList();
        
        // Build paginated response
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("content", content);
        response.put("currentPage", page);
        response.put("totalElements", totalElements);
        response.put("totalPages", totalPages);
        response.put("size", size);
        response.put("hasNext", page < totalPages - 1);
        response.put("hasPrevious", page > 0);
        
        return response;
    }
    
    /**
     * API 4: Get workout statistics by date range (for charts)
     * Returns daily aggregated data
     */
    public List<java.util.Map<String, Object>> getWorkoutStats(java.time.LocalDate from, java.time.LocalDate to) {
        log.info("Getting workout statistics from {} to {}", from, to);
        
        List<Object[]> rawStats = workoutLogRepository.findWorkoutStatsByDateRange(from, to);
        
        return rawStats.stream().map(stat -> {
            java.util.Map<String, Object> dayStats = new java.util.HashMap<>();
            dayStats.put("date", stat[0].toString()); // LocalDate as String
            dayStats.put("totalCaloriesBurned", stat[1] != null ? ((Number) stat[1]).intValue() : 0);
            dayStats.put("totalDuration", stat[2] != null ? ((Number) stat[2]).intValue() : 0);
            dayStats.put("workoutCount", stat[3] != null ? ((Number) stat[3]).longValue() : 0L);
            return dayStats;
        }).toList();
    }
    
    /**
     * Build workout log response
     */
    private WorkoutLogResponse buildWorkoutLogResponse(WorkoutLog workoutLog, Exercise exercise) {
        // Determine log type: if notes contain "Completed as planned", it's AS_PLANNED, otherwise MANUAL
        String logType = (workoutLog.getNotes() != null && workoutLog.getNotes().contains("Completed as planned")) 
            ? "AS_PLANNED" : "MANUAL";
        
        return WorkoutLogResponse.builder()
            .id(workoutLog.getId())
            .sessionExerciseId(workoutLog.getSessionExerciseId())
            .exerciseId(exercise.getId())
            .exerciseName(exercise.getName())
            .exerciseType(exercise.getExerciseType().name())
            .sets(workoutLog.getSets())
            .reps(workoutLog.getReps())
            .weightKg(workoutLog.getWeightKg())
            .durationMinutes(workoutLog.getDurationMinutes())
            .distanceKm(workoutLog.getDistanceKm())
            .caloriesBurned(workoutLog.getCaloriesBurned())
            .notes(workoutLog.getNotes())
            .loggedAt(workoutLog.getLoggedAt())
            .logType(logType)
            .build();
    }
}
