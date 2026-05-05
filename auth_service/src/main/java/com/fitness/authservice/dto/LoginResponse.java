package com.fitness.authservice.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String userId;
    private String email;
    private String role;
    private String token; // Chỉ dùng internal, không trả về client
    private String message;
}
