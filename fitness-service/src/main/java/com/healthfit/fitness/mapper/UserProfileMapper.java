package com.healthfit.fitness.mapper;

import com.healthfit.fitness.dto.UserProfileResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Mapper to convert User Service data to Fitness Service format
 */
@Component
public class UserProfileMapper {
    
    /**
     * Map activityLevel to experienceLevel
     * VERY_ACTIVE/EXTRA_ACTIVE → ADVANCED
     * MODERATELY_ACTIVE → INTERMEDIATE
     * Others → BEGINNER
     */
    public String mapActivityLevelToExperienceLevel(String activityLevel) {
        if (activityLevel == null) {
            return "BEGINNER";
        }
        
        return switch (activityLevel) {
            case "VERY_ACTIVE", "EXTRA_ACTIVE" -> "ADVANCED";
            case "MODERATELY_ACTIVE" -> "INTERMEDIATE";
            default -> "BEGINNER";
        };
    }
    
    /**
     * Map trainingLocation to equipmentAvailable
     * GYM → ["ALL"]
     * HOME_BASIC → ["DUMBBELL", "RESISTANCE_BAND", "PULL_UP_BAR"]
     * HOME_NO_EQUIPMENT → []
     */
    public List<String> mapTrainingLocationToEquipment(String trainingLocation) {
        if (trainingLocation == null) {
            return List.of();
        }
        
        return switch (trainingLocation) {
            case "GYM" -> List.of("ALL");
            case "HOME_BASIC" -> List.of("DUMBBELL", "RESISTANCE_BAND", "PULL_UP_BAR");
            case "HOME_NO_EQUIPMENT" -> List.of(); // Empty = bodyweight only
            default -> List.of();
        };
    }
    
    /**
     * Map injuries from User Service to Fitness Service format
     * User Service already uses correct format (LOWER_BACK, KNEE, etc.)
     * Just convert Set to List and filter out NONE
     */
    public List<String> mapInjuries(Set<String> injuries) {
        if (injuries == null || injuries.isEmpty()) {
            return List.of();
        }
        
        return injuries.stream()
            .filter(injury -> !"NONE".equals(injury))
            .toList();
    }
}
