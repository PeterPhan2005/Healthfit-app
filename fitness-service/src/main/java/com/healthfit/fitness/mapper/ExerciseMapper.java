package com.healthfit.fitness.mapper;

import com.healthfit.fitness.dto.ExerciseDTO;
import com.healthfit.fitness.dto.ExerciseDetailDTO;
import com.healthfit.fitness.entity.Exercise;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExerciseMapper {

    /**
     * Convert Exercise entity to ExerciseDTO (list view - no detailed instructions)
     */
    public ExerciseDTO toDTO(Exercise exercise) {
        if (exercise == null) {
            return null;
        }

        ExerciseDTO dto = new ExerciseDTO();
        dto.setId(exercise.getId());
        dto.setName(exercise.getName());
        dto.setDescription(exercise.getDescription());
        dto.setExerciseType(exercise.getExerciseType() != null ? exercise.getExerciseType().name() : null);
        dto.setDifficultyLevel(exercise.getDifficultyLevel() != null ? exercise.getDifficultyLevel().name() : null);
        dto.setPrimaryMuscleGroup(exercise.getPrimaryMuscleGroup() != null ? exercise.getPrimaryMuscleGroup().name() : null);
        dto.setRequiredEquipment(exercise.getRequiredEquipment());
        dto.setImageUrl(exercise.getImageUrl());
        dto.setVideoUrl(exercise.getVideoUrl());

        return dto;
    }

    /**
     * Convert Exercise entity to ExerciseDetailDTO (detail view - includes all details)
     */
    public ExerciseDetailDTO toDetailDTO(Exercise exercise) {
        if (exercise == null) {
            return null;
        }

        ExerciseDetailDTO dto = new ExerciseDetailDTO();
        dto.setId(exercise.getId());
        dto.setName(exercise.getName());
        dto.setDescription(exercise.getDescription());
        dto.setExerciseType(exercise.getExerciseType() != null ? exercise.getExerciseType().name() : null);
        dto.setDifficultyLevel(exercise.getDifficultyLevel() != null ? exercise.getDifficultyLevel().name() : null);
        dto.setPrimaryMuscleGroup(exercise.getPrimaryMuscleGroup() != null ? exercise.getPrimaryMuscleGroup().name() : null);
        dto.setRequiredEquipment(exercise.getRequiredEquipment());
        dto.setAvoidIfInjured(exercise.getAvoidIfInjured());
        dto.setVideoUrl(exercise.getVideoUrl());
        dto.setImageUrl(exercise.getImageUrl());
        
        // Recommendations for STRENGTH exercises
        dto.setRecommendedSets(exercise.getRecommendedSets());
        dto.setRecommendedRepsMin(exercise.getRecommendedRepsMin());
        dto.setRecommendedRepsMax(exercise.getRecommendedRepsMax());
        dto.setRestSeconds(exercise.getRestSeconds());
        dto.setCaloriesPerRep(exercise.getCaloriesPerRep());
        
        // Recommendations for CARDIO exercises
        dto.setRecommendedDurationMinutes(exercise.getRecommendedDurationMinutes());
        dto.setRecommendedDistanceKm(exercise.getRecommendedDistanceKm());
        dto.setRecommendedPace(exercise.getRecommendedPace());
        dto.setCaloriesPerMinute(exercise.getCaloriesPerMinute());

        return dto;
    }

    /**
     * Convert list of Exercise entities to list of ExerciseDTOs
     */
    public List<ExerciseDTO> toDTOList(List<Exercise> exercises) {
        if (exercises == null) {
            return null;
        }

        return exercises.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
