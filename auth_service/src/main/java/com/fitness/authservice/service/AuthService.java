package com.fitness.authservice.service;

import com.fitness.authservice.client.UserClient;
import com.fitness.authservice.dto.LoginResponse;
import com.fitness.authservice.dto.RegisterResponse;
import com.fitness.authservice.entity.Account;
import com.fitness.authservice.repository.AccountRepository;
import com.fitness.authservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {
    
    @Autowired 
    private AccountRepository repository;
    
    @Autowired 
    private PasswordEncoder passwordEncoder;
    
    @Autowired 
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserClient userClient;
    
    // --- LOGIN ---
    public LoginResponse login(String email, String password) {
        Account account = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }
        
        String token = jwtUtil.generateToken(account.getAccountId(), account.getEmail(), account.getRole());
        
        // Trả về thông tin user kèm token
        LoginResponse response = new LoginResponse();
        response.setUserId(account.getAccountId());
        response.setEmail(account.getEmail());
        response.setRole(account.getRole());
        response.setToken(token);
        
        return response;
    }
    
    // --- REGISTER RESPONSE ---
    @Transactional(rollbackFor = Exception.class)
    public RegisterResponse registerWithResponse(String email, String password, String fullName) {
        if (repository.existsByEmail(email)) {
            throw new RuntimeException("Email already taken");
        }
        
        // 1. Tạo Account trong Auth DB
        String newUserId = UUID.randomUUID().toString();
        Account account = new Account();
        account.setAccountId(newUserId);
        account.setEmail(email);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRole("USER");
        repository.save(account);
        
        // 2. Gọi User Service để khởi tạo Profile rỗng (Sync ID)
        try {
            Map<String, Object> profileRequest = new HashMap<>();
            profileRequest.put("userId", newUserId);
            profileRequest.put("fullName", fullName);
            profileRequest.put("gender", "MALE"); // Default, user sửa sau
            profileRequest.put("activityLevel", "SEDENTARY"); // Default
            profileRequest.put("heightCm", 170.0); // Default height
            profileRequest.put("weightKg", 70.0); // Default weight
            profileRequest.put("goal", "MAINTAIN"); // Default goal
            profileRequest.put("trainingLocation", "GYM"); // Default location
            
            // Gọi User Service qua Feign Client
            userClient.createProfile(profileRequest);
        } catch (Exception e) {
            // QUAN TRỌNG: Phải ném lỗi ra để Transaction rollback lại việc save account
            System.err.println("Failed to create user profile: " + e.getMessage());
            throw new RuntimeException("Failed to create user profile. Rolling back account creation.", e);
        }
        
        RegisterResponse response = new RegisterResponse();
        response.setUserId(newUserId);
        response.setEmail(email);
        response.setMessage("User registered successfully");
        
        return response;
    }
    
    /**
     * Generate JWT token for user (used by register endpoint)
     */
    public String generateTokenForUser(String userId, String email) {
        return jwtUtil.generateToken(userId, email, "USER");
    }
    
    /**
     * Get user info by userId (for internal service calls)
     * Used by Notification Service to get user email
     */
    public Map<String, Object> getUserInfoById(String userId) {
        Account account = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", account.getAccountId());
        userInfo.put("email", account.getEmail());
        userInfo.put("role", account.getRole());
        
        return userInfo;
    }
}
