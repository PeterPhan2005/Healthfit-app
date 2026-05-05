package com.healthfit.chat.controller;

import com.healthfit.chat.dto.ChatHistoryResponse;
import com.healthfit.chat.dto.ChatRequest;
import com.healthfit.chat.dto.ChatResponse;
import com.healthfit.chat.service.ChatService;
import com.healthfit.common.dto.ApiResponse;
import com.healthfit.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {
    
    private final ChatService chatService;
    
    /**
     * Send a message to AI and get response
     * POST /api/chat/message
     */
    @PostMapping("/message")
    public ResponseEntity<ApiResponse<ChatResponse>> sendMessage(
            @Valid @RequestBody ChatRequest request,
            HttpServletRequest httpRequest
    ) {
        String userId = getCurrentUserId();
        String authToken = getAuthToken(httpRequest);
        
        log.info("POST /api/chat/message - User: {}", userId);
        
        // Use default history limit of 10 messages
        ChatResponse response = chatService.chat(
            userId, 
            request.getMessage(), 
            authToken,
            10
        );
        
        return ResponseEntity.ok(
            ApiResponse.success("Message sent successfully", response)
        );
    }
    
    /**
     * Get chat history (paginated)
     * GET /api/chat/history
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<Page<ChatHistoryResponse>>> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String userId = getCurrentUserId();
        log.info("GET /api/chat/history - User: {}, Page: {}, Size: {}", userId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ChatHistoryResponse> history = chatService.getHistory(userId, pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Chat history retrieved successfully", history)
        );
    }
    
    /**
     * Delete a specific message
     * DELETE /api/chat/history/{id}
     */
    @DeleteMapping("/history/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(@PathVariable Long id) {
        String userId = getCurrentUserId();
        log.info("DELETE /api/chat/history/{} - User: {}", id, userId);
        
        chatService.deleteMessage(userId, id);
        
        return ResponseEntity.ok(
            ApiResponse.success("Message deleted successfully", null)
        );
    }
    
    /**
     * Delete all chat history for current user
     * DELETE /api/chat/history
     */
    @DeleteMapping("/history")
    public ResponseEntity<ApiResponse<Void>> deleteAllHistory() {
        String userId = getCurrentUserId();
        log.info("DELETE /api/chat/history - User: {}", userId);
        
        chatService.deleteAllHistory(userId);
        
        return ResponseEntity.ok(
            ApiResponse.success("All chat history deleted successfully", null)
        );
    }
    
    /**
     * Get chat statistics
     * GET /api/chat/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        String userId = getCurrentUserId();
        log.info("GET /api/chat/stats - User: {}", userId);
        
        long messageCount = chatService.getMessageCount(userId);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMessages", messageCount);
        stats.put("userId", userId);
        
        return ResponseEntity.ok(
            ApiResponse.success("Chat statistics retrieved successfully", stats)
        );
    }
    
    /**
     * Get suggested questions
     * GET /api/chat/suggestions
     */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSuggestions() {
        log.info("GET /api/chat/suggestions");
        
        Map<String, Object> suggestions = new HashMap<>();
        suggestions.put("questions", new String[]{
            "Hôm nay tôi nên ăn gì?",
            "Tôi nên tập bài tập nào?",
            "Phân tích tiến độ của tôi tuần này",
            "Tôi có đang đạt mục tiêu không?",
            "Gợi ý thực đơn giảm cân cho tôi",
            "Tôi nên tập bao nhiêu lần mỗi tuần?",
            "Làm sao để tăng cơ hiệu quả?",
            "Tôi cần bổ sung protein không?"
        });
        
        return ResponseEntity.ok(
            ApiResponse.success("Suggestions retrieved successfully", suggestions)
        );
    }
    
    /**
     * Health check endpoint
     * GET /api/chat/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "chat-service"
        ));
    }
    
    private String getCurrentUserId() {
        // Get from SecurityContext (set by JwtAuthenticationFilter)
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() != null) {
            return authentication.getPrincipal().toString();
        }
        
        log.error("User ID not found in SecurityContext");
        throw new UnauthorizedException("Invalid user ID in token");
    }
    
    private String getAuthToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken;
        }
        
        // If no Authorization header, try to build from cookie
        // This is a fallback, normally the token should be in header
        return "Bearer " + request.getAttribute("jwt_token");
    }
}
