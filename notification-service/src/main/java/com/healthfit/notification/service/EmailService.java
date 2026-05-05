package com.healthfit.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    /**
     * Send workout reminder email
     */
    public void sendWorkoutReminder(String toEmail, String userName, String workoutPlan) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("⏰ Workout Reminder - Time to Exercise! 💪");
            message.setText(buildEmailContent(userName, workoutPlan));
            
            mailSender.send(message);
            log.info("Workout reminder email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }

    /**
     * Build email content
     */
    private String buildEmailContent(String userName, String workoutPlan) {
        return String.format("""
            Hi %s! 👋
            
            It's time for your workout! 💪
            
            Today's Workout Plan:
            %s
            
            Remember:
            - Warm up before starting
            - Stay hydrated
            - Listen to your body
            - Cool down after finishing
            
            Let's crush this workout! 🔥
            
            Best regards,
            HealthFit Team
            """, userName, workoutPlan);
    }

    /**
     * Send test email
     */
    public void sendTestEmail(String toEmail) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Test Email from HealthFit");
            message.setText("This is a test email. Your email configuration is working!");
            
            mailSender.send(message);
            log.info("Test email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send test email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send test email", e);
        }
    }
}
