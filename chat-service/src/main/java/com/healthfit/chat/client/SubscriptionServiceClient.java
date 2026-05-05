package com.healthfit.chat.client;

import com.healthfit.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign Client for Subscription Service
 * Used to check chat quota before processing messages
 */
@FeignClient(
    name = "subscription-service", 
    url = "${service.subscription.url}", 
    configuration = com.healthfit.chat.config.FeignConfig.class
)
public interface SubscriptionServiceClient {
    
    /**
     * Check and increment chat quota for the user
     * Returns 200 OK if quota available
     * Returns 403 Forbidden if quota exceeded
     * 
     * @param userId User ID from X-User-Id header
     * @return ApiResponse with success/failure
     */
    @PostMapping("/api/subscriptions/quota/chat/check")
    ApiResponse<Void> checkChatQuota(@RequestHeader("X-User-Id") String userId);
}
