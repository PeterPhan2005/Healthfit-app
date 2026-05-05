package com.healthfit.notification.dto;

import com.healthfit.notification.entity.WorkoutReminder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReminderResponse {

    private Long id;
    private String userId;
    private Integer reminderHour;
    private Integer reminderMinute;
    private String reminderTime; // Formatted: "08:00"
    private Boolean isEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ReminderResponse from(WorkoutReminder reminder) {
        return ReminderResponse.builder()
                .id(reminder.getId())
                .userId(reminder.getUserId())
                .reminderHour(reminder.getReminderHour())
                .reminderMinute(reminder.getReminderMinute())
                .reminderTime(reminder.getFormattedTime())
                .isEnabled(reminder.getIsEnabled())
                .createdAt(reminder.getCreatedAt())
                .updatedAt(reminder.getUpdatedAt())
                .build();
    }
}
