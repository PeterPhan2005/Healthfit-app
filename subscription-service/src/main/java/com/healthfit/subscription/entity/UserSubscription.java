package com.healthfit.subscription.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User Subscription Entity - Track PRO status
 */
@Entity
@Table(name = "user_subscriptions", indexes = {
    @Index(name = "idx_subscription_user", columnList = "userId", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 36)
    private String userId;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPro = false;

    @Column
    private LocalDateTime proExpiryDate;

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
     * Check if PRO is active
     */
    public boolean isProActive() {
        return isPro && proExpiryDate != null && proExpiryDate.isAfter(LocalDateTime.now());
    }
}
