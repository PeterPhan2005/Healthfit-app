package com.healthfit.notification.service;

import com.healthfit.notification.entity.WorkoutReminder;
import com.healthfit.notification.repository.WorkoutReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    private final WorkoutReminderRepository reminderRepository;

    /**
     * Create or update reminder for user
     */
    @Transactional
    public WorkoutReminder setReminder(String userId, int hour, int minute) {
        log.info("Setting reminder for user {}: {}:{}", userId, hour, minute);

        Optional<WorkoutReminder> existingReminder = reminderRepository.findByUserId(userId);

        if (existingReminder.isPresent()) {
            // Update existing reminder
            WorkoutReminder reminder = existingReminder.get();
            reminder.setReminderHour(hour);
            reminder.setReminderMinute(minute);
            reminder.setIsEnabled(true);
            return reminderRepository.save(reminder);
        } else {
            // Create new reminder
            WorkoutReminder reminder = WorkoutReminder.builder()
                    .userId(userId)
                    .reminderHour(hour)
                    .reminderMinute(minute)
                    .isEnabled(true)
                    .build();
            return reminderRepository.save(reminder);
        }
    }

    /**
     * Get reminder for user
     */
    @Transactional(readOnly = true)
    public Optional<WorkoutReminder> getReminder(String userId) {
        return reminderRepository.findByUserId(userId);
    }

    /**
     * Delete reminder for user
     */
    @Transactional
    public void deleteReminder(String userId) {
        log.info("Deleting reminder for user {}", userId);
        reminderRepository.findByUserId(userId)
                .ifPresent(reminderRepository::delete);
    }

    /**
     * Toggle reminder on/off
     */
    @Transactional
    public WorkoutReminder toggleReminder(String userId) {
        log.info("Toggling reminder for user {}", userId);
        
        WorkoutReminder reminder = reminderRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Reminder not found for user: " + userId));
        
        reminder.setIsEnabled(!reminder.getIsEnabled());
        return reminderRepository.save(reminder);
    }

    /**
     * Check if user has reminder
     */
    @Transactional(readOnly = true)
    public boolean hasReminder(String userId) {
        return reminderRepository.existsByUserId(userId);
    }
}
