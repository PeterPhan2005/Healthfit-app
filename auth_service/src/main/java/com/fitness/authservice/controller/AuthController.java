package com.fitness.authservice.controller;

import com.fitness.authservice.dto.*;
import com.fitness.authservice.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    
    @Autowired 
    private AuthService authService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request, HttpServletResponse httpResponse) {
        try {
            RegisterResponse response = authService.registerWithResponse(
                request.getEmail(), 
                request.getPassword(), 
                request.getFullName()
            );
            
            // Generate JWT token and set HttpOnly cookie (same as login)
            String token = authService.generateTokenForUser(response.getUserId(), response.getEmail());
            
            Cookie cookie = new Cookie("accessToken", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(false);
            cookie.setPath("/");
            cookie.setMaxAge(24 * 60 * 60); // 1 day
            httpResponse.addCookie(cookie);
            
            // Return user data (without token in body)
            Map<String, Object> data = new HashMap<>();
            data.put("userId", response.getUserId());
            data.put("email", response.getEmail());
            data.put("role", "USER");
            
            return ResponseEntity.ok(new ApiResponse(true, "User registered successfully", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Registration failed: " + e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request, HttpServletResponse httpResponse) {
        try {
            // 1. Lấy thông tin user và token
            LoginResponse loginResponse = authService.login(request.getEmail(), request.getPassword());
            
            // 2. Tạo HttpOnly Cookie
            Cookie cookie = new Cookie("accessToken", loginResponse.getToken());
            cookie.setHttpOnly(true); // Quan trọng: JS không đọc được
            cookie.setSecure(false);  // Để true nếu chạy HTTPS
            cookie.setPath("/");      // Cookie có hiệu lực toàn domain
            cookie.setMaxAge(24 * 60 * 60); // 1 ngày
            
            // 3. Gắn vào response
            httpResponse.addCookie(cookie);
            
            // 4. Trả về JSON với userId, email, role (không trả token trong body)
            Map<String, Object> data = new HashMap<>();
            data.put("userId", loginResponse.getUserId());
            data.put("email", loginResponse.getEmail());
            data.put("role", loginResponse.getRole());
            
            return ResponseEntity.ok(new ApiResponse(true, "Login successful", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Login failed: " + e.getMessage()));
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletResponse response) {
        try {
            // Xóa cookie bằng cách set MaxAge = 0 và value rỗng
            Cookie cookie = new Cookie("accessToken", "");
            cookie.setHttpOnly(true);
            cookie.setSecure(false); // Phải khớp với lúc tạo cookie
            cookie.setPath("/");
            cookie.setMaxAge(0); // Xóa cookie ngay lập tức
            response.addCookie(cookie);
            
            return ResponseEntity.ok(new ApiResponse(true, "Logged out successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Logout failed: " + e.getMessage()));
        }
    }
    
    /**
     * Internal API: Get user info by userId
     * Used by Notification Service to get user email
     * No authentication required (internal service call)
     */
    @GetMapping("/internal/user/{userId}")
    public ResponseEntity<ApiResponse> getUserInfo(@PathVariable String userId) {
        try {
            Map<String, Object> userInfo = authService.getUserInfoById(userId);
            return ResponseEntity.ok(new ApiResponse(true, "User info retrieved successfully", userInfo));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "User not found: " + e.getMessage()));
        }
    }
}
