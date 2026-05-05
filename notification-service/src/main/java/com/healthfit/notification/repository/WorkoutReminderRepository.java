package com.healthfit.notification.repository;

import com.healthfit.notification.entity.WorkoutReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkoutReminderRepository extends JpaRepository<WorkoutReminder, Long> {

    /**
     * Find reminder by user ID
     */
    Optional<WorkoutReminder> findByUserId(String userId);

    /**
     * Find all reminders for specific time (enabled only)
     */
    @Query("SELECT r FROM WorkoutReminder r WHERE " +
           "r.reminderHour = :hour AND " +
           "r.reminderMinute = :minute AND " +
           "r.isEnabled = true")
    List<WorkoutReminder> findByReminderTime(
        @Param("hour") int hour,
        @Param("minute") int minute
    );

    /**
     * Check if user already has a reminder
     */
    boolean existsByUserId(String userId);
}
