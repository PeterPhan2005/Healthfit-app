package com.healthfit.fitness.repository;

import com.healthfit.fitness.entity.SessionExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionExerciseRepository extends JpaRepository<SessionExercise, Long> {
    
    List<SessionExercise> findByWorkoutSessionIdOrderByExerciseOrderAsc(Long workoutSessionId);
    
    void deleteByWorkoutSessionId(Long workoutSessionId);
}
