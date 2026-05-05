package com.fitness.userservice.controller;

import com.fitness.userservice.dto.ApiResponse;
import com.fitness.userservice.dto.UserProfileRequest;
import com.fitness.userservice.dto.UserProfileResponse;
import com.fitness.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    // Endpoint INTERNAL - Dành cho Auth Service gọi (không cần JWT)
    @PostMapping("/internal/create")
    public ResponseEntity<ApiResponse> createProfileInternal(@RequestBody UserProfileRequest request) {
        try {
            UserProfileResponse profile = userService.createProfile(request);
            return ResponseEntity.ok(new ApiResponse(true, "Profile created successfully", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to create profile: " + e.getMessage()));
        }
    }
    
    // Endpoint PUBLIC - Dành cho User gọi (cần JWT)
    // Lấy userId từ JWT token, không cần truyền trong path
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse> getUserProfile(Authentication authentication) {
        try {
            // Lấy userId từ JWT token
            String userId = (String) authentication.getPrincipal();
            UserProfileResponse profile = userService.getProfile(userId);
            return ResponseEntity.ok(new ApiResponse(true, "Profile retrieved successfully", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to get profile: " + e.getMessage()));
        }
    }
    
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse> updateProfile(
            @RequestBody UserProfileRequest request,
            Authentication authentication) {
        try {
            // Lấy userId từ JWT token
            String userId = (String) authentication.getPrincipal();
            request.setUserId(userId);
            UserProfileResponse profile = userService.updateProfile(request);
            return ResponseEntity.ok(new ApiResponse(true, "Profile updated successfully", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to update profile: " + e.getMessage()));
        }
    }
    
    @PatchMapping("/profile/weight")
    public ResponseEntity<ApiResponse> updateWeight(
            @RequestBody com.fitness.userservice.dto.UpdateWeightRequest req, 
            Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            UserProfileResponse res = userService.updateWeight(userId, req.getWeightKg());
            return ResponseEntity.ok(new ApiResponse(true, "Cân nặng đã cập nhật, TDEE sẽ được điều chỉnh!", res));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to update weight: " + e.getMessage()));
        }
    }
    
    // Get profile history range (For body metrics chart)
    @GetMapping("/profile/range")
    public ResponseEntity<ApiResponse> getProfileRange(
            @RequestParam java.time.LocalDate from,
            @RequestParam java.time.LocalDate to,
            Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            var data = userService.getProfileRange(userId, from, to);
            return ResponseEntity.ok(new ApiResponse(true, "Lịch sử chỉ số cơ thể từ " + from + " đến " + to, data));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to fetch profile history: " + e.getMessage()));
        }
    }
    
    // Endpoint INTERNAL - Dành cho các Service khác gọi (Workout Service, Meal Service)
    // Không check quyền user, chỉ check IP hoặc Security Group (trong thực tế)
    @GetMapping("/internal/info/{userId}")
    public ResponseEntity<ApiResponse> getUserProfileInternal(@PathVariable String userId) {
        try {
            UserProfileResponse profile = userService.getProfile(userId);
            return ResponseEntity.ok(new ApiResponse(true, "Internal profile fetch success", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "User not found"));
        }
    }
}
