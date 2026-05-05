package com.healthfit.fitness.client;

import com.healthfit.common.dto.ApiResponse;
import com.healthfit.fitness.dto.UserProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client to communicate with User Service
 */
@FeignClient(name = "user-service", url = "${user-service.url}")
public interface UserServiceClient {
    
    @GetMapping("/api/v1/users/internal/info/{userId}")
    ApiResponse<UserProfileResponse> getUserProfile(@PathVariable("userId") String userId);
}
