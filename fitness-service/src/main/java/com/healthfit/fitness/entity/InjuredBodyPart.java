package com.healthfit.fitness.entity;

/**
 * InjuredBodyPart - Simplified body parts for injury tracking
 * Used in both UserFitnessProfile and Exercise contraindications
 */
public enum InjuredBodyPart {
    LOWER_BACK("Lower Back"),
    UPPER_BACK("Upper Back"),
    NECK("Neck"),
    SHOULDER("Shoulder"),
    ELBOW("Elbow"),
    WRIST("Wrist"),
    HIP("Hip"),
    KNEE("Knee"),
    ANKLE("Ankle"),
    CHEST("Chest"),
    CORE("Core/Abs");
    
    private final String displayName;
    
    InjuredBodyPart(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
