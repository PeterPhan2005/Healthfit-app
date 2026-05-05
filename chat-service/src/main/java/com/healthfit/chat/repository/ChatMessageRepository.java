package com.healthfit.chat.repository;

import com.healthfit.chat.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    /**
     * Get paginated chat history for a user
     */
    Page<ChatMessage> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    
    /**
     * Get recent N messages for conversation context
     */
    List<ChatMessage> findTop10ByUserIdOrderByCreatedAtDesc(String userId);
    
    /**
     * Delete all messages for a user
     */
    void deleteByUserId(String userId);
    
    /**
     * Count total messages for a user
     */
    long countByUserId(String userId);
}
