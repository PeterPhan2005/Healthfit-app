package com.healthfit.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private Long messageId;
    private String userMessage;
    private String aiResponse;
    private LocalDateTime timestamp;
    private ContextInfo contextUsed;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContextInfo {
        private Integer historyMessages;
        private Integer workoutDays;
        private Integer mealDays;
        private Boolean hasUserProfile;
    }
}
