package com.healthfit.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Feign Client for Auth Service
 * Used to get user information (email)
 */
@FeignClient(
    name = "auth-service",
    url = "${service.auth.url}"
)
public interface AuthServiceClient {

    /**
     * Get user info (internal endpoint)
     * @param userId User ID
     * @return User info with email, role
     */
    @GetMapping("/api/v1/auth/internal/user/{userId}")
    Map<String, Object> getUserInfo(@PathVariable("userId") String userId);
}
