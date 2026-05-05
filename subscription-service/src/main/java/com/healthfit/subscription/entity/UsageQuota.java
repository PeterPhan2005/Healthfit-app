package com.healthfit.subscription.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Usage Quota Entity - Track user usage for FREE vs PRO limits
 */
@Entity
@Table(name = "usage_quotas", indexes = {
    @Index(name = "idx_quota_user_month", columnList = "userId,month", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsageQuota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String userId;

    @Column(nullable = false, length = 7)
    private String month; // Format: "2025-01"

    @Column(nullable = false)
    @Builder.Default
    private Integer metricsCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer workoutsCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer mealsCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer calculationsToday = 0;

    @Column
    private LocalDate lastCalculationDate;

    // NEW: Chat quota tracking
    @Column(nullable = false)
    @Builder.Default
    private Integer chatMessagesToday = 0;

    @Column
    private LocalDate lastChatDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Reset daily calculation count if date changed
     * @deprecated Calculations are now unlimited for all users
     */
    @Deprecated
    public void resetCalculationsIfNewDay() {
        LocalDate today = LocalDate.now();
        if (lastCalculationDate == null || !lastCalculationDate.equals(today)) {
            calculationsToday = 0;
            lastCalculationDate = today;
        }
    }

    /**
     * Reset daily chat count if date changed
     */
    public void resetChatIfNewDay() {
        LocalDate today = LocalDate.now();
        if (lastChatDate == null || !lastChatDate.equals(today)) {
            chatMessagesToday = 0;
            lastChatDate = today;
        }
    }
}

