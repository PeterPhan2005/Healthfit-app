package com.healthfit.notification.controller;

import com.healthfit.notification.dto.ApiResponse;
import com.healthfit.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications/test")
@RequiredArgsConstructor
@Slf4j
public class TestController {

    private final EmailService emailService;

    /**
     * Test email sending
     * POST /api/notifications/test/email
     */
    @PostMapping("/email")
    public ResponseEntity<ApiResponse<String>> testEmail(
            @RequestParam String email) {
        
        log.info("POST /api/notifications/test/email - Email: {}", email);

        try {
            emailService.sendTestEmail(email);
            return ResponseEntity.ok(ApiResponse.success(
                    "Test email sent successfully",
                    "Check your inbox: " + email
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(
                    "Failed to send email: " + e.getMessage()
            ));
        }
    }

    /**
     * Get current server time (VN timezone)
     * GET /api/notifications/test/time
     */
    @GetMapping("/time")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentTime() {
        log.info("GET /api/notifications/test/time");

        ZonedDateTime nowVN = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        
        Map<String, Object> timeInfo = new HashMap<>();
        timeInfo.put("timezone", "Asia/Ho_Chi_Minh");
        timeInfo.put("currentTime", nowVN.toString());
        timeInfo.put("hour", nowVN.getHour());
        timeInfo.put("minute", nowVN.getMinute());
        timeInfo.put("second", nowVN.getSecond());
        timeInfo.put("formattedTime", String.format("%02d:%02d:%02d", 
                nowVN.getHour(), nowVN.getMinute(), nowVN.getSecond()));

        return ResponseEntity.ok(ApiResponse.success(
                "Current time retrieved successfully",
                timeInfo
        ));
    }

    /**
     * Health check
     * GET /api/notifications/test/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success(
                "Notification Service is running",
                "OK"
        ));
    }
}
