package com.fitness.mealservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    
    // For backward compatibility
    public boolean isSuccess() {
        return success;
    }
    
    public T getData() {
        return data;
    }
}
