package com.healthfit.notification.service;

import com.healthfit.notification.client.AuthServiceClient;
import com.healthfit.notification.client.FitnessServiceClient;
import com.healthfit.notification.entity.WorkoutReminder;
import com.healthfit.notification.repository.WorkoutReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final WorkoutReminderRepository reminderRepository;
    private final EmailService emailService;
    private final AuthServiceClient authServiceClient;
    private final FitnessServiceClient fitnessServiceClient;

    @Value("${app.timezone:Asia/Ho_Chi_Minh}")
    private String timezone;

    /**
     * Check and send reminders every minute
     * Runs at second 0 of every minute
     */
    @Scheduled(cron = "0 * * * * *")
    public void checkAndSendReminders() {
        // Get current time in Vietnam timezone
        ZonedDateTime nowVN = ZonedDateTime.now(ZoneId.of(timezone));
        int currentHour = nowVN.getHour();
        int currentMinute = nowVN.getMinute();

        log.debug("Checking reminders for time: {}:{} (VN timezone)", 
                String.format("%02d", currentHour), 
                String.format("%02d", currentMinute));

        // Find all reminders for this time
        List<WorkoutReminder> reminders = reminderRepository.findByReminderTime(currentHour, currentMinute);

        if (reminders.isEmpty()) {
            log.debug("No reminders found for {}:{}", currentHour, currentMinute);
            return;
        }

        log.info("Found {} reminder(s) for {}:{}", reminders.size(), currentHour, currentMinute);

        // Send email to each user
        for (WorkoutReminder reminder : reminders) {
            try {
                sendReminderEmail(reminder);
            } catch (Exception e) {
                log.error("Failed to send reminder to user {}: {}", reminder.getUserId(), e.getMessage());
            }
        }
    }

    /**
     * Send reminder email to user
     */
    private void sendReminderEmail(WorkoutReminder reminder) {
        String userId = reminder.getUserId();
        
        try {
            // Get user info from Auth Service
            Map<String, Object> userInfo = getUserInfo(userId);
            String userEmail = getUserEmail(userInfo);
            String userName = getUserName(userEmail); // Extract name from email
            
            // Get workout plan from Fitness Service for today
            String workoutPlan = getWorkoutPlanForToday(userId);

            log.info("Sending workout reminder to user {}: {}", userId, userEmail);
            
            emailService.sendWorkoutReminder(userEmail, userName, workoutPlan);
        } catch (Exception e) {
            log.error("Failed to get user info for userId {}: {}", userId, e.getMessage());
            // Fallback to mock data if services are down
            String userEmail = "user-" + userId.substring(0, 8) + "@example.com";
            String userName = "User " + userId.substring(0, 8);
            String workoutPlan = getMockWorkoutPlan(userId);
            
            log.warn("Using fallback email for user {}: {}", userId, userEmail);
            emailService.sendWorkoutReminder(userEmail, userName, workoutPlan);
        }
    }

    /**
     * Get user info from Auth Service
     */
    private Map<String, Object> getUserInfo(String userId) {
        try {
            return authServiceClient.getUserInfo(userId);
        } catch (Exception e) {
            log.error("Error calling Auth Service for userId {}: {}", userId, e.getMessage());
            throw e;
        }
    }

    /**
     * Extract email from user info
     */
    private String getUserEmail(Map<String, Object> userInfo) {
        Object data = userInfo.get("data");
        if (data instanceof Map) {
            Map<String, Object> userData = (Map<String, Object>) data;
            Object email = userData.get("email");
            if (email != null) {
                return email.toString();
            }
        }
        throw new RuntimeException("Email not found in user info");
    }

    /**
     * Extract name from email (before @)
     */
    private String getUserName(String email) {
        if (email != null && email.contains("@")) {
            return email.substring(0, email.indexOf("@"));
        }
        return "User"; // Fallback
    }

    /**
     * Get workout plan for today from Fitness Service
     */
    private String getWorkoutPlanForToday(String userId) {
        try {
            LocalDate today = LocalDate.now(ZoneId.of(timezone));
            log.info("Fetching workout plan for user {} on date {}", userId, today);
            
            Map<String, Object> response = fitnessServiceClient.getWorkoutSessionByDate(userId, today);
            
            // Check if response has data
            Object data = response.get("data");
            if (data == null) {
                log.info("No workout session found for user {} on {}", userId, today);
                return "No workout scheduled for today. Take a rest day! 💪";
            }
            
            // Parse workout session
            if (data instanceof Map) {
                Map<String, Object> session = (Map<String, Object>) data;
                return formatWorkoutPlan(session);
            }
            
            return getMockWorkoutPlan(userId);
        } catch (Exception e) {
            log.error("Failed to get workout plan from Fitness Service: {}", e.getMessage());
            return getMockWorkoutPlan(userId);
        }
    }
    
    /**
     * Format workout session into readable text
     */
    private String formatWorkoutPlan(Map<String, Object> session) {
        StringBuilder plan = new StringBuilder();
        
        // Add session info
        String dayOfWeek = (String) session.get("dayOfWeek");
        Integer weekNumber = (Integer) session.get("weekNumber");
        Integer duration = (Integer) session.get("estimatedDurationMinutes");
        
        plan.append(String.format("📅 Week %d - %s\n", weekNumber, dayOfWeek));
        plan.append(String.format("⏱️ Duration: %d minutes\n\n", duration));
        
        // Add exercises
        Object exercisesObj = session.get("exercises");
        if (exercisesObj instanceof List) {
            List<Map<String, Object>> exercises = (List<Map<String, Object>>) exercisesObj;
            
            for (int i = 0; i < exercises.size(); i++) {
                Map<String, Object> exercise = exercises.get(i);
                String name = (String) exercise.get("exerciseName");
                String type = (String) exercise.get("exerciseType");
                
                plan.append(String.format("%d. %s", i + 1, name));
                
                // Add details based on type
                if ("CARDIO".equals(type)) {
                    Integer durationMin = (Integer) exercise.get("durationMinutes");
                    if (durationMin != null) {
                        plan.append(String.format(" - %d minutes", durationMin));
                    }
                } else {
                    Integer sets = (Integer) exercise.get("sets");
                    Integer reps = (Integer) exercise.get("reps");
                    if (sets != null && reps != null) {
                        plan.append(String.format(" - %d sets x %d reps", sets, reps));
                    }
                }
                
                plan.append("\n");
            }
        }
        
        return plan.toString();
    }

    /**
     * Mock: Get workout plan (fallback when Fitness Service is down)
     */
    private String getMockWorkoutPlan(String userId) {
        // Mock workout plans
        String[] workoutPlans = {
            """
            1. Warm-up: 5 minutes jogging
            2. Push-ups: 3 sets x 15 reps
            3. Squats: 3 sets x 20 reps
            4. Plank: 3 sets x 30 seconds
            5. Cool-down: 5 minutes stretching
            """,
            """
            1. Warm-up: 5 minutes jumping jacks
            2. Bench Press: 4 sets x 12 reps
            3. Deadlifts: 4 sets x 10 reps
            4. Pull-ups: 3 sets x 8 reps
            5. Cool-down: 5 minutes stretching
            """,
            """
            1. Warm-up: 5 minutes cycling
            2. Lunges: 3 sets x 15 reps each leg
            3. Dumbbell Rows: 3 sets x 12 reps
            4. Burpees: 3 sets x 10 reps
            5. Cool-down: 5 minutes yoga
            """
        };

        // Return random workout plan based on userId
        int index = Math.abs(userId.hashCode()) % workoutPlans.length;
        return workoutPlans[index];
    }
}
