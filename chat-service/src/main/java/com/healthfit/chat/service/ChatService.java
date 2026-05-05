package com.healthfit.chat.service;

import com.healthfit.chat.client.SubscriptionServiceClient;
import com.healthfit.chat.client.UserServiceClient;
import com.healthfit.chat.dto.*;
import com.healthfit.chat.entity.ChatMessage;
import com.healthfit.chat.repository.ChatMessageRepository;
import com.healthfit.common.dto.ApiResponse;
import com.healthfit.common.exception.ForbiddenException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    
    private final ChatMessageRepository chatMessageRepository;
    private final GeminiService geminiService;
    private final PromptBuilder promptBuilder;
    private final UserServiceClient userServiceClient;
    private final SubscriptionServiceClient subscriptionServiceClient;
    
    @Transactional
    public ChatResponse chat(String userId, String userMessage, String authToken, Integer historyLimit) {
        log.info("Processing chat for user: {}", userId);
        
        // 1. CHECK QUOTA FIRST - Before any expensive operations
        try {
            log.debug("Checking chat quota for user: {}", userId);
            subscriptionServiceClient.checkChatQuota(userId);
            log.debug("Chat quota check passed for user: {}", userId);
        } catch (FeignException.Forbidden e) {
            log.warn("Chat quota exceeded for user: {}", userId);
            throw new ForbiddenException("You've reached your daily chat limit. Upgrade to PRO for unlimited chat!");
        } catch (FeignException e) {
            log.error("Error checking chat quota for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to check chat quota. Please try again.");
        }
        
        // 2. Get conversation history
        List<ChatMessage> history = getRecentHistory(userId, historyLimit != null ? historyLimit : 10);
        
        // 3. Get user profile only (no workout/meal data)
        UserProfileDTO profile = getUserProfile(userId);
        
        // 4. Build full prompt (only with user profile)
        String fullPrompt = promptBuilder.buildFullPrompt(profile, history, userMessage);
        
        // 5. Call Gemini API (only after quota check passes)
        String aiResponse = geminiService.generateResponse(fullPrompt);
        
        // 6. Save Q&A pair as single record
        ChatMessage chatMessage = ChatMessage.builder()
            .userId(userId)
            .userMessage(userMessage)
            .aiResponse(aiResponse)
            .build();
        ChatMessage savedMessage = chatMessageRepository.save(chatMessage);
        
        // 7. Build response
        return ChatResponse.builder()
            .messageId(savedMessage.getId())
            .userMessage(userMessage)
            .aiResponse(aiResponse)
            .timestamp(savedMessage.getCreatedAt())
            .contextUsed(ChatResponse.ContextInfo.builder()
                .historyMessages(history.size())
                .workoutDays(0)
                .mealDays(0)
                .hasUserProfile(profile != null)
                .build())
            .build();
    }
    
    public Page<ChatHistoryResponse> getHistory(String userId, Pageable pageable) {
        log.info("Getting chat history for user: {}", userId);
        
        Page<ChatMessage> messages = chatMessageRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        
        return messages.map(msg -> ChatHistoryResponse.builder()
            .id(msg.getId())
            .userMessage(msg.getUserMessage())
            .aiResponse(msg.getAiResponse())
            .createdAt(msg.getCreatedAt())
            .build());
    }
    
    @Transactional
    public void deleteMessage(String userId, Long messageId) {
        log.info("Deleting message {} for user: {}", messageId, userId);
        
        ChatMessage message = chatMessageRepository.findById(messageId)
            .orElseThrow(() -> new RuntimeException("Message not found"));
        
        if (!message.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized to delete this message");
        }
        
        chatMessageRepository.delete(message);
    }
    
    @Transactional
    public void deleteAllHistory(String userId) {
        log.info("Deleting all chat history for user: {}", userId);
        chatMessageRepository.deleteByUserId(userId);
    }
    
    public long getMessageCount(String userId) {
        return chatMessageRepository.countByUserId(userId);
    }
    
    private List<ChatMessage> getRecentHistory(String userId, int limit) {
        List<ChatMessage> messages = chatMessageRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
        Collections.reverse(messages); // Reverse to get chronological order
        return messages.stream().limit(limit).collect(Collectors.toList());
    }
    
    private UserProfileDTO getUserProfile(String userId) {
        try {
            log.debug("Fetching user profile for userId: {}", userId);
            
            // Call internal API - không cần JWT token
            ApiResponse<UserProfileResponse> profileResponse = userServiceClient.getUserProfileInternal(userId);
            UserProfileResponse profile = profileResponse.getData();
            
            if (profile == null) {
                log.warn("User profile is null");
                return null;
            }
            
            log.debug("User profile fetched: userId={}, name={}", profile.getUserId(), profile.getFullName());
            
            // Map UserProfileResponse to UserProfileDTO
            return UserProfileDTO.builder()
                .userId(profile.getUserId())
                .fullName(profile.getFullName())
                .tdee(profile.getTdee())
                .bmi(profile.getBmi())
                .message(profile.getMessage())
                .goal(profile.getGoal())
                .activityLevel(profile.getActivityLevel())
                .build();
            
        } catch (Exception e) {
            log.error("Failed to get user profile: {}", e.getMessage(), e);
            return null;
        }
    }
}
