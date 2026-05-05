package com.healthfit.subscription.controller;

import com.healthfit.subscription.entity.UserSubscription;
import com.healthfit.subscription.repository.UserSubscriptionRepository;
import com.healthfit.subscription.service.QuotaService;
import com.healthfit.subscription.service.VNPayService;
import com.healthfit.common.dto.ApiResponse;
import com.healthfit.common.exception.ResourceNotFoundException;
import com.healthfit.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Subscription Controller - Manage PRO subscriptions
 */
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {

    private final UserSubscriptionRepository userSubscriptionRepository;
    private final QuotaService quotaService;
    private final VNPayService vnPayService;

    /**
     * Get quota status
     * GET /api/subscriptions/quota
     */
    @GetMapping("/quota")
    public ResponseEntity<ApiResponse<QuotaService.QuotaStatus>> getQuotaStatus(HttpServletRequest request) {
        String userId = getUserIdFromRequest(request);
        log.info("GET /api/subscriptions/quota - User ID: {}", userId);

        QuotaService.QuotaStatus status = quotaService.getQuotaStatus(userId);

        return ResponseEntity.ok(ApiResponse.success("Quota status retrieved successfully", status));
    }

    /**
     * Get subscription status
     * GET /api/subscriptions/status
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSubscriptionStatus(HttpServletRequest request) {
        String userId = getUserIdFromRequest(request);
        log.info("GET /api/subscriptions/status - User ID: {}", userId);

        UserSubscription subscription = userSubscriptionRepository.findByUserId(userId)
                .orElseGet(() -> UserSubscription.builder()
                        .userId(userId)
                        .isPro(false)
                        .build());

        boolean isProActive = subscription.isProActive();

        Map<String, Object> status = Map.of(
            "isPremium", isProActive,  // Changed from isPro to isPremium for frontend consistency
            "plan", isProActive ? "PRO" : "FREE",
            "expiryDate", subscription.getProExpiryDate() != null ? subscription.getProExpiryDate() : "N/A"
        );

        return ResponseEntity.ok(ApiResponse.success("Subscription status retrieved successfully", status));
    }

    /**
     * Create VNPay payment URL
     * POST /api/subscriptions/create-payment
     * Note: Subscription is always 1 month (99,000 VND)
     */
    @PostMapping("/create-payment")
    public ResponseEntity<ApiResponse<Map<String, String>>> createPayment(
            jakarta.servlet.http.HttpServletRequest httpRequest
    ) {
        String userId = getUserIdFromRequest(httpRequest);
        int months = 1; // Fixed to 1 month subscription
        
        log.info("POST /api/subscriptions/create-payment - User ID: {}, Months: {}", userId, months);

        String paymentUrl = vnPayService.createPaymentUrl(userId, months, httpRequest);

        Map<String, String> result = Map.of(
            "paymentUrl", paymentUrl,
            "amount", String.valueOf(99000 * months),
            "months", String.valueOf(months)
        );

        return ResponseEntity.ok(ApiResponse.success("Payment URL created successfully", result));
    }

    /**
     * VNPay payment callback
     * GET /api/subscriptions/payment-callback
     */
    @GetMapping("/payment-callback")
    public ResponseEntity<String> paymentCallback(@RequestParam Map<String, String> params) {
        log.info("GET /api/subscriptions/payment-callback");

        Map<String, String> result = vnPayService.processCallback(params);

        if ("success".equals(result.get("status"))) {
            // Auto redirect to frontend subscription page with success status
            String redirectUrl = "http://localhost:3000/subscription?status=success&txnRef=" + result.get("txnRef");
            
            return ResponseEntity.status(302)
                .header("Location", redirectUrl)
                .body("<html><body>Redirecting...</body></html>");
        } else {
            // Auto redirect to frontend subscription page with failed status
            String redirectUrl = "http://localhost:3000/subscription?status=failed&responseCode=" + 
                result.getOrDefault("responseCode", "99");
            
            return ResponseEntity.status(302)
                .header("Location", redirectUrl)
                .body("<html><body>Redirecting...</body></html>");
        }
    }

    /**
     * Get payment history
     * GET /api/subscriptions/payment-history
     */
    @GetMapping("/payment-history")
    public ResponseEntity<ApiResponse<java.util.List<com.healthfit.subscription.entity.Payment>>> getPaymentHistory(HttpServletRequest request) {
        String userId = getUserIdFromRequest(request);
        log.info("GET /api/subscriptions/payment-history - User ID: {}", userId);

        java.util.List<com.healthfit.subscription.entity.Payment> payments = vnPayService.getPaymentHistory(userId);

        return ResponseEntity.ok(ApiResponse.success("Payment history retrieved successfully", payments));
    }

    // NOTE: Old quota endpoints (metrics, workouts, meals, calculations) have been removed
    // These quotas are no longer enforced in the current system
    // Only chat quota is enforced (see checkChatQuota endpoint below)

    /**
     * Check and increment chat messages quota (for Chat Service)
     * POST /api/subscriptions/quota/chat/check
     * 
     * FREE users: 25 messages/day
     * PRO users: unlimited
     */
    @PostMapping("/quota/chat/check")
    public ResponseEntity<ApiResponse<Void>> checkChatQuota(HttpServletRequest request) {
        String userId = getUserIdFromRequest(request);
        log.info("POST /api/subscriptions/quota/chat/check - User ID: {}", userId);
        quotaService.checkAndIncrementChatMessages(userId);
        return ResponseEntity.ok(ApiResponse.success("Chat quota checked and incremented", null));
    }

    /**
     * Get user ID from SecurityContext (set by JWT filter)
     */
    private String getUserIdFromRequest(HttpServletRequest request) {
        // Get from SecurityContext (set by JwtAuthenticationFilter)
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() != null) {
            return authentication.getPrincipal().toString();
        }
        
        // Fallback: try header (for internal service calls without JWT)
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader != null && !userIdHeader.trim().isEmpty()) {
            return userIdHeader;
        }
        
        throw new UnauthorizedException("User ID not found in request");
    }
}

