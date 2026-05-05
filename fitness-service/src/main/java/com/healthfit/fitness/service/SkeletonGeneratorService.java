package com.healthfit.fitness.service;

import com.healthfit.fitness.dto.SkeletonSlot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service để generate skeleton (khung xương) cho workout plan
 * Skeleton định nghĩa cấu trúc buổi tập dựa trên level và goal
 * 
 * RULES:
 * 1. Mỗi ngày tập chỉ được tối đa 1 bài COMPOUND, còn lại là ISOLATION
 * 2. 1 tuần chỉ được tối đa 1 buổi ABS/CARDIO (nếu không phải giảm mỡ)
 * 3. Nếu chế độ giảm mỡ (LOSING_WEIGHT) thì tối đa 2 ngày CARDIO/tuần
 */
@Service
@Slf4j
public class SkeletonGeneratorService {
    
    /**
     * Generate skeleton dựa trên experience level và day index
     * 
     * NOTE: Goal is NOT used for skeleton generation!
     * All goals have the same workout structure (strength + cardio).
     * Goal only affects diet (calorie intake) in Meal Service.
     * 
     * @param experienceLevel BEGINNER, INTERMEDIATE, ADVANCED
     * @param dayIndex Day index in workout week (0, 1, 2, 3, 4...)
     * @return List of skeleton slots
     */
    public List<SkeletonSlot> generateSkeleton(String experienceLevel, int dayIndex) {
        log.debug("Generating skeleton for level: {}, dayIndex: {}", experienceLevel, dayIndex);
        
        return switch (experienceLevel) {
            case "BEGINNER" -> generateBeginnerSkeleton(dayIndex);
            case "INTERMEDIATE" -> generateIntermediateSkeleton(dayIndex);
            case "ADVANCED" -> generateAdvancedSkeleton(dayIndex);
            default -> {
                log.warn("Unknown experience level: {}, defaulting to INTERMEDIATE", experienceLevel);
                yield generateIntermediateSkeleton(dayIndex);
            }
        };
    }
    
    /**
     * Check if this day should be CARDIO day
     * Rule: Only 1 CARDIO day per week (last day = Friday)
     */
    private boolean isCardioDay(int dayIndex, int totalDays) {
        // CARDIO day is always the LAST day of the week
        return dayIndex == (totalDays - 1);
    }
    
    /**
     * Get workout days per week dựa trên experience level
     * 
     * @param experienceLevel BEGINNER, INTERMEDIATE, ADVANCED
     * @return Number of workout days per week
     */
    public int getWorkoutDaysPerWeek(String experienceLevel) {
        return switch (experienceLevel) {
            case "BEGINNER" -> 3;        // 3 ngày/tuần (Mon, Wed, Fri)
            case "INTERMEDIATE" -> 4;    // 4 ngày/tuần (Mon, Tue, Thu, Fri)
            case "ADVANCED" -> 5;        // 5 ngày/tuần (Mon, Tue, Wed, Thu, Fri)
            default -> 4;                // Default: INTERMEDIATE
        };
    }
    
    /**
     * Get default workout days dựa trên experience level
     * 
     * @param experienceLevel BEGINNER, INTERMEDIATE, ADVANCED
     * @return List of day names
     */
    public List<String> getDefaultWorkoutDays(String experienceLevel) {
        return switch (experienceLevel) {
            case "BEGINNER" -> List.of("MONDAY", "WEDNESDAY", "FRIDAY");
            case "INTERMEDIATE" -> List.of("MONDAY", "TUESDAY", "THURSDAY", "FRIDAY");
            case "ADVANCED" -> List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY");
            default -> List.of("MONDAY", "TUESDAY", "THURSDAY", "FRIDAY"); // Default: INTERMEDIATE
        };
    }
    
    /**
     * BEGINNER: 3-4 bài tập/buổi (Full Body A/B + CARDIO day)
     * RULE: 1 COMPOUND + 2-3 ISOLATION per session
     * Last day is FULL CARDIO day
     */
    private List<SkeletonSlot> generateBeginnerSkeleton(int dayIndex) {
        int totalDays = getWorkoutDaysPerWeek("BEGINNER");
        
        // Last day is CARDIO day
        if (isCardioDay(dayIndex, totalDays)) {
            return generateCardioDay();
        }
        
        // Other days: Xen kẽ Full Body A và B
        if (dayIndex % 2 == 0) {
            return generateFullBodyA(dayIndex, totalDays);
        } else {
            return generateFullBodyB(dayIndex, totalDays);
        }
    }
    
    /**
     * Full Body A: 1 COMPOUND (Legs) + 3 ISOLATION (Chest, Back, Shoulders)
     */
    private List<SkeletonSlot> generateFullBodyA(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Legs
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("LEGS_COMPOUND")
            .targetMuscleGroup("LEGS")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("CHEST_ISO")
            .targetMuscleGroup("CHEST")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("BACK_ISO")
            .targetMuscleGroup("BACK")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("SHOULDERS_ISO")
            .targetMuscleGroup("SHOULDERS")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Full Body A with {} slots (1 compound + 3 isolation)", slots.size());
        return slots;
    }
    
    /**
     * Full Body B: 1 COMPOUND (Chest) + 3 ISOLATION (Legs, Arms, ABS)
     */
    private List<SkeletonSlot> generateFullBodyB(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Chest
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("CHEST_COMPOUND")
            .targetMuscleGroup("CHEST")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("LEGS_ISO")
            .targetMuscleGroup("LEGS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("ARMS_ISO")
            .targetMuscleGroup("ARMS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("ABS_ISO")
            .targetMuscleGroup("ABS")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Full Body B with {} slots (1 compound + 3 isolation)", slots.size());
        return slots;
    }
    
    /**
     * INTERMEDIATE: 4-5 bài tập/buổi (Upper/Lower split + CARDIO day)
     * RULE: 1 COMPOUND + 3-4 ISOLATION per session
     * Last day is FULL CARDIO day
     */
    private List<SkeletonSlot> generateIntermediateSkeleton(int dayIndex) {
        int totalDays = getWorkoutDaysPerWeek("INTERMEDIATE");
        
        // Last day is CARDIO day
        if (isCardioDay(dayIndex, totalDays)) {
            return generateCardioDay();
        }
        
        // Other days: Xen kẽ Upper/Lower
        if (dayIndex % 2 == 0) {
            return generateUpperDay(dayIndex, totalDays);
        } else {
            return generateLowerDay(dayIndex, totalDays);
        }
    }
    
    /**
     * Upper Day: 1 COMPOUND (Chest) + 4 ISOLATION (Back, Shoulders, Arms×2)
     */
    private List<SkeletonSlot> generateUpperDay(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Chest
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("CHEST_COMPOUND")
            .targetMuscleGroup("CHEST")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("BACK_ISO")
            .targetMuscleGroup("BACK")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("SHOULDERS_ISO")
            .targetMuscleGroup("SHOULDERS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("ARMS_ISO_1")
            .targetMuscleGroup("ARMS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(5)
            .slotName("ARMS_ISO_2")
            .targetMuscleGroup("ARMS")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Upper Day with {} slots (1 compound + 4 isolation)", slots.size());
        return slots;
    }
    
    /**
     * Lower Day: 1 COMPOUND (Legs Squat) + 3 ISOLATION (Legs, Glutes, ABS)
     */
    private List<SkeletonSlot> generateLowerDay(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Legs Squat
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("LEGS_SQUAT")
            .targetMuscleGroup("LEGS")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("LEGS_ISO")
            .targetMuscleGroup("LEGS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("GLUTES_ISO")
            .targetMuscleGroup("GLUTES")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("ABS_ISO")
            .targetMuscleGroup("ABS")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Lower Day with {} slots (1 compound + 3 isolation)", slots.size());
        return slots;
    }
    
    /**
     * ADVANCED: 5-6 bài tập/buổi (PPL split + CARDIO day)
     * RULE: 1 COMPOUND + 4-5 ISOLATION per session
     * Last day is FULL CARDIO day
     */
    private List<SkeletonSlot> generateAdvancedSkeleton(int dayIndex) {
        int totalDays = getWorkoutDaysPerWeek("ADVANCED");
        
        // Last day is CARDIO day
        if (isCardioDay(dayIndex, totalDays)) {
            return generateCardioDay();
        }
        
        // Other days: Xoay vòng Push/Pull/Legs/Push
        return switch (dayIndex) {
            case 0 -> generatePushDay(dayIndex, totalDays);
            case 1 -> generatePullDay(dayIndex, totalDays);
            case 2 -> generateLegsDay(dayIndex, totalDays);
            case 3 -> generatePushDay(dayIndex, totalDays); // Push again
            default -> generatePushDay(dayIndex, totalDays);
        };
    }
    
    /**
     * CARDIO Day: Full cardio session (no strength training)
     * This is the ONLY cardio day in the week
     */
    private List<SkeletonSlot> generateCardioDay() {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // Full CARDIO session
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("CARDIO_MAIN")
            .targetMuscleGroup("CARDIO")
            .exerciseType("CARDIO")
            .build());
        
        log.debug("Generated CARDIO Day with 1 cardio exercise");
        return slots;
    }
    
    /**
     * Push Day: 1 COMPOUND (Chest) + 4-5 ISOLATION (Chest, Shoulders, Triceps)
     */
    private List<SkeletonSlot> generatePushDay(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Chest
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("CHEST_COMPOUND")
            .targetMuscleGroup("CHEST")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("CHEST_ISO_1")
            .targetMuscleGroup("CHEST")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("CHEST_ISO_2")
            .targetMuscleGroup("CHEST")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("SHOULDERS_ISO_1")
            .targetMuscleGroup("SHOULDERS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(5)
            .slotName("SHOULDERS_ISO_2")
            .targetMuscleGroup("SHOULDERS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(6)
            .slotName("TRICEPS_ISO")
            .targetMuscleGroup("ARMS")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Push Day with {} slots (1 compound + 5 isolation)", slots.size());
        return slots;
    }
    
    /**
     * Pull Day: 1 COMPOUND (Back) + 4-5 ISOLATION (Back, Biceps)
     */
    private List<SkeletonSlot> generatePullDay(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Back
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("BACK_COMPOUND")
            .targetMuscleGroup("BACK")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("BACK_ISO_1")
            .targetMuscleGroup("BACK")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("BACK_ISO_2")
            .targetMuscleGroup("BACK")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("BICEPS_ISO_1")
            .targetMuscleGroup("ARMS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(5)
            .slotName("BICEPS_ISO_2")
            .targetMuscleGroup("ARMS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(6)
            .slotName("BACK_ISO_3")
            .targetMuscleGroup("BACK")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Pull Day with {} slots (1 compound + 5 isolation)", slots.size());
        return slots;
    }
    
    /**
     * Legs Day: 1 COMPOUND (Legs Squat) + 4-5 ISOLATION (Legs, Glutes, Calves)
     */
    private List<SkeletonSlot> generateLegsDay(int dayIndex, int totalDays) {
        List<SkeletonSlot> slots = new ArrayList<>();
        
        // 1 COMPOUND: Legs Squat
        slots.add(SkeletonSlot.builder()
            .slotOrder(1)
            .slotName("LEGS_SQUAT")
            .targetMuscleGroup("LEGS")
            .exerciseType("COMPOUND")
            .build());
        
        // ISOLATION exercises
        slots.add(SkeletonSlot.builder()
            .slotOrder(2)
            .slotName("LEGS_ISO_QUADS")
            .targetMuscleGroup("LEGS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(3)
            .slotName("LEGS_ISO_HAMS")
            .targetMuscleGroup("LEGS")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(4)
            .slotName("GLUTES_ISO")
            .targetMuscleGroup("GLUTES")
            .exerciseType("ISOLATION")
            .build());
        
        slots.add(SkeletonSlot.builder()
            .slotOrder(5)
            .slotName("LEGS_ISO_CALVES")
            .targetMuscleGroup("LEGS")
            .exerciseType("ISOLATION")
            .build());
        
        log.debug("Generated Legs Day with {} slots (1 compound + 4 isolation)", slots.size());
        return slots;
    }
}
