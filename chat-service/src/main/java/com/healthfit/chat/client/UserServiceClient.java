package com.healthfit.chat.client;

import com.healthfit.chat.dto.UserProfileResponse;
import com.healthfit.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${service.user.url}", configuration = com.healthfit.chat.config.FeignConfig.class)
public interface UserServiceClient {
    
    // Internal API - không cần JWT token
    @GetMapping("/api/v1/users/internal/info/{userId}")
    ApiResponse<UserProfileResponse> getUserProfileInternal(@PathVariable("userId") String userId);
}
