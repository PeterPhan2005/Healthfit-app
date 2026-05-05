package com.healthfit.notification.controller;

import com.healthfit.notification.dto.ApiResponse;
import com.healthfit.notification.dto.ReminderRequest;
import com.healthfit.notification.dto.ReminderResponse;
import com.healthfit.notification.entity.WorkoutReminder;
import com.healthfit.notification.service.ReminderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications/reminder")
@RequiredArgsConstructor
@Slf4j
public class ReminderController {

    private final ReminderService reminderService;

    /**
     * Create or update reminder
     * POST /api/notifications/reminder
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ReminderResponse>> setReminder(
            HttpServletRequest httpRequest,
            @Valid @RequestBody ReminderRequest request) {
        
        String userId = getUserIdFromRequest(httpRequest);
        
        log.info("POST /api/notifications/reminder - User: {}, Time: {}:{}", 
                userId, request.getHour(), request.getMinute());

        WorkoutReminder reminder = reminderService.setReminder(
                userId, 
                request.getHour(), 
                request.getMinute()
        );

        return ResponseEntity.ok(ApiResponse.success(
                "Reminder set successfully",
                ReminderResponse.from(reminder)
        ));
    }

    /**
     * Get reminder
     * GET /api/notifications/reminder
     */
    @GetMapping
    public ResponseEntity<ApiResponse<ReminderResponse>> getReminder(HttpServletRequest httpRequest) {
        
        String userId = getUserIdFromRequest(httpRequest);
        log.info("GET /api/notifications/reminder - User: {}", userId);

        return reminderService.getReminder(userId)
                .map(reminder -> ResponseEntity.ok(ApiResponse.success(
                        "Reminder retrieved successfully",
                        ReminderResponse.from(reminder)
                )))
                .orElse(ResponseEntity.ok(ApiResponse.success(
                        "No reminder found",
                        null
                )));
    }

    /**
     * Delete reminder
     * DELETE /api/notifications/reminder
     */
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteReminder(HttpServletRequest httpRequest) {
        
        String userId = getUserIdFromRequest(httpRequest);
        log.info("DELETE /api/notifications/reminder - User: {}", userId);

        reminderService.deleteReminder(userId);

        return ResponseEntity.ok(ApiResponse.success(
                "Reminder deleted successfully",
                null
        ));
    }

    /**
     * Toggle reminder on/off
     * PATCH /api/notifications/reminder/toggle
     */
    @PatchMapping("/toggle")
    public ResponseEntity<ApiResponse<ReminderResponse>> toggleReminder(HttpServletRequest httpRequest) {
        
        String userId = getUserIdFromRequest(httpRequest);
        log.info("PATCH /api/notifications/reminder/toggle - User: {}", userId);

        try {
            WorkoutReminder reminder = reminderService.toggleReminder(userId);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Reminder toggled successfully",
                    ReminderResponse.from(reminder)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Check if user has reminder
     * GET /api/notifications/reminder/exists
     */
    @GetMapping("/exists")
    public ResponseEntity<ApiResponse<Boolean>> hasReminder(HttpServletRequest httpRequest) {
        
        String userId = getUserIdFromRequest(httpRequest);
        log.info("GET /api/notifications/reminder/exists - User: {}", userId);

        boolean exists = reminderService.hasReminder(userId);

        return ResponseEntity.ok(ApiResponse.success(
                exists ? "User has reminder" : "User has no reminder",
                exists
        ));
    }

    /**
     * Get user ID from request attribute (set by JWT filter)
     */
    private String getUserIdFromRequest(HttpServletRequest request) {
        // Get from JWT filter (request attribute)
        Object userIdAttr = request.getAttribute("userId");
        if (userIdAttr != null) {
            return userIdAttr.toString();
        }
        
        throw new RuntimeException("User ID not found in request");
    }
}
