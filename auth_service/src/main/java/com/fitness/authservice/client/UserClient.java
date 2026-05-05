package com.fitness.authservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

// name: tên service (tùy ý nếu không dùng Eureka), url: lấy từ properties
@FeignClient(name = "user-service", url = "${application.user-service.url}")
public interface UserClient {
    
    // Gọi vào endpoint INTERNAL bên User Service
    @PostMapping("/internal/create")
    void createProfile(@RequestBody Map<String, Object> request);
}
