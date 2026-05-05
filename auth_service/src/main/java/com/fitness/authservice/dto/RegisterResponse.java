package com.fitness.authservice.dto;

import lombok.Data;

@Data
public class RegisterResponse {
    private String userId;
    private String email;
    private String message;
}
