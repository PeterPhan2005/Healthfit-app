package com.healthfit.fitness.repository;

import com.healthfit.fitness.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    
    // Find by muscle group
    List<Exercise> findByPrimaryMuscleGroup(Exercise.MuscleGroup muscleGroup);
    
    // Find by difficulty level
    List<Exercise> findByDifficultyLevel(Exercise.DifficultyLevel difficultyLevel);
    
    // Find by exercise type
    List<Exercise> findByExerciseType(Exercise.ExerciseType exerciseType);
    
    // Search by name
    List<Exercise> findByNameContainingIgnoreCase(String name);
    
    // Find by muscle group and difficulty
    List<Exercise> findByPrimaryMuscleGroupAndDifficultyLevel(
        Exercise.MuscleGroup muscleGroup, 
        Exercise.DifficultyLevel difficultyLevel
    );
}
