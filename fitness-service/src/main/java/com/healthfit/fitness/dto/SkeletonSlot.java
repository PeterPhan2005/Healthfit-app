package com.healthfit.fitness.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Skeleton Slot - Định nghĩa tiêu chí chọn bài tập cho mỗi slot trong buổi tập
 * Không lưu DB, chỉ dùng runtime để generate workout plan
 */
@Data
@Builder
public class SkeletonSlot {
    
    /**
     * Thứ tự slot trong buổi tập (1, 2, 3...)
     */
    private Integer slotOrder;
    
    /**
     * Tên slot để dễ debug
     * Ví dụ: "MAIN_LIFT", "SECONDARY", "ACCESSORY", "ISOLATION", "CARDIO"
     */
    private String slotName;
    
    /**
     * Nhóm cơ mục tiêu
     * Giá trị: CHEST, BACK, LEGS, SHOULDERS, ARMS, ABS, GLUTES, FULL_BODY, CARDIO
     */
    private String targetMuscleGroup;
    
    /**
     * Loại bài tập
     * Giá trị: COMPOUND, ISOLATION, CARDIO
     */
    private String exerciseType;
}
