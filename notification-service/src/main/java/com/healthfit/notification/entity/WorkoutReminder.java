package com.healthfit.notification.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "workout_reminders", indexes = {
    @Index(name = "idx_reminder_time", columnList = "reminderHour,reminderMinute,isEnabled"),
    @Index(name = "idx_user_id", columnList = "userId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 36)
    private String userId;

    @Column(nullable = false)
    private Integer reminderHour; // 0-23 (24h format)

    @Column(nullable = false)
    private Integer reminderMinute; // 0-59

    @Column(nullable = false)
    @Builder.Default
    private Boolean isEnabled = true;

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
     * Get formatted time string (HH:mm)
     */
    public String getFormattedTime() {
        return String.format("%02d:%02d", reminderHour, reminderMinute);
    }
}
