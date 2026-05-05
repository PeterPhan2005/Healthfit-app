package com.healthfit.fitness.service;

import com.healthfit.fitness.entity.Exercise;
import com.healthfit.fitness.repository.ExerciseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service for exercise operations with caching support.
 * Implements caching strategy for exercise database and filtered queries.
 * 
 * Requirements: Performance optimization
 */
@Service
public class ExerciseService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExerciseService.class);
    
    private final ExerciseRepository exerciseRepository;
    
    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }
    
    /**
     * Get all exercises from database.
     * Cached indefinitely (24 hours) as exercise database rarely changes.
     * 
     * @return List of all exercises
     */
    @Cacheable(value = "exercises", key = "'all'")
    public List<Exercise> getAllExercises() {
        logger.debug("Fetching all exercises from database (cache miss)");
        return exerciseRepository.findAll();
    }
    
    /**
     * Get exercise by ID.
     * Cached indefinitely (24 hours) as exercise data rarely changes.
     * 
     * @param id Exercise ID
     * @return Optional containing exercise if found
     */
    @Cacheable(value = "exercises", key = "#id")
    public Optional<Exercise> getExerciseById(Long id) {
        logger.debug("Fetching exercise by ID: {} (cache miss)", id);
        return exerciseRepository.findById(id);
    }
    
    /**
     * Find exercises by muscle group
     */
    public List<Exercise> findByMuscleGroup(Exercise.MuscleGroup muscleGroup) {
        return exerciseRepository.findByPrimaryMuscleGroup(muscleGroup);
    }
    
    /**
     * Find exercises by difficulty level
     */
    public List<Exercise> findByDifficultyLevel(Exercise.DifficultyLevel difficultyLevel) {
        return exerciseRepository.findByDifficultyLevel(difficultyLevel);
    }
}
