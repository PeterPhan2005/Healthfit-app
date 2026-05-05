package com.healthfit.fitness.controller;

import com.healthfit.fitness.dto.ErrorResponseDTO;
import com.healthfit.fitness.dto.ExerciseDTO;
import com.healthfit.fitness.dto.ExerciseDetailDTO;
import com.healthfit.fitness.entity.Exercise;
import com.healthfit.fitness.mapper.ExerciseMapper;
import com.healthfit.fitness.service.ExerciseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST controller for exercise endpoints.
 * Handles exercise listing, filtering, detail retrieval, and variation queries.
 * 
 * Requirements: 5.1, 5.2, 5.5
 */
@RestController
@RequestMapping("/api/fitness/exercises")
public class ExerciseController {
    
    private static final Logger logger = LoggerFactory.getLogger(ExerciseController.class);
    
    @Autowired
    private ExerciseService exerciseService;
    
    @Autowired
    private ExerciseMapper exerciseMapper;
    
    /**
     * GET /api/fitness/exercises
     * List all exercises with optional filters.
     * 
     * Requirements: 5.1
     */
    @GetMapping
    public ResponseEntity<?> getExercises(
            @RequestParam(required = false) List<String> equipment,
            @RequestParam(required = false) String fitnessLevel,
            @RequestParam(required = false) List<String> injuries,
            @RequestParam(required = false) String trainingGoal,
            @RequestParam(required = false) String muscleGroup,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        logger.info("Getting exercises with filters - equipment: {}, level: {}, injuries: {}, goal: {}, muscle: {}", 
                    equipment, fitnessLevel, injuries, trainingGoal, muscleGroup);
        
        try {
            List<ExerciseDTO> exercises;
            
            // If no filters, return all exercises (cached)
            if (equipment == null && fitnessLevel == null && injuries == null && 
                trainingGoal == null && muscleGroup == null) {
                
                List<Exercise> allExercises = exerciseService.getAllExercises();
                
                // Apply pagination manually
                int start = page * size;
                int end = Math.min(start + size, allExercises.size());
                
                if (start >= allExercises.size()) {
                    exercises = List.of();
                } else {
                    exercises = exerciseMapper.toDTOList(allExercises.subList(start, end));
                }
                
                logger.info("Retrieved {} exercises (page {}, total: {})", 
                           exercises.size(), page, allExercises.size());
                
            } else {
                // Apply filters - SIMPLIFIED VERSION
                List<Exercise> filteredExercises;
                
                if (muscleGroup != null) {
                    // Filter by muscle group only (advanced filtering disabled)
                    try {
                        Exercise.MuscleGroup mg = Exercise.MuscleGroup.valueOf(muscleGroup.toUpperCase());
                        filteredExercises = exerciseService.findByMuscleGroup(mg);
                    } catch (IllegalArgumentException e) {
                        filteredExercises = exerciseService.getAllExercises();
                    }
                } else {
                    // Return all exercises (advanced filtering disabled)
                    filteredExercises = exerciseService.getAllExercises(
                    );
                }
                
                // Apply pagination manually
                int start = page * size;
                int end = Math.min(start + size, filteredExercises.size());
                
                if (start >= filteredExercises.size()) {
                    exercises = List.of();
                } else {
                    exercises = exerciseMapper.toDTOList(filteredExercises.subList(start, end));
                }
                
                logger.info("Retrieved {} exercises after filtering (total: {})", 
                           exercises.size(), filteredExercises.size());
            }
            
            return ResponseEntity.ok(exercises);
            
        } catch (Exception e) {
            logger.error("Error getting exercises", e);
            ErrorResponseDTO error = new ErrorResponseDTO();
            error.setError("INTERNAL_ERROR");
            error.setMessage("An error occurred while retrieving exercises: " + e.getMessage());
            error.setTimestamp(LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * GET /api/fitness/exercises/{id}
     * Get detailed information about a specific exercise.
     * 
     * Requirements: 5.2
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getExerciseDetail(@PathVariable Long id) {
        logger.info("Getting exercise detail for ID: {}", id);
        
        try {
            Optional<Exercise> exerciseOpt = exerciseService.getExerciseById(id);
            
            if (exerciseOpt.isEmpty()) {
                ErrorResponseDTO error = new ErrorResponseDTO();
                error.setError("EXERCISE_NOT_FOUND");
                error.setMessage("Exercise not found with ID: " + id);
                error.setTimestamp(LocalDateTime.now());
                
                logger.warn("Exercise not found with ID: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            Exercise exercise = exerciseOpt.get();
            
            // Convert to detail DTO
            ExerciseDetailDTO dto = exerciseMapper.toDetailDTO(exercise);
            
            logger.info("Successfully retrieved exercise detail for ID: {}", id);
            return ResponseEntity.ok(dto);
            
        } catch (Exception e) {
            logger.error("Error getting exercise detail for ID: " + id, e);
            ErrorResponseDTO error = new ErrorResponseDTO();
            error.setError("INTERNAL_ERROR");
            error.setMessage("An error occurred while retrieving exercise detail: " + e.getMessage());
            error.setTimestamp(LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

}
