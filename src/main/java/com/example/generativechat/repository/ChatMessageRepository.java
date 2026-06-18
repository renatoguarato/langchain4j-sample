package com.example.generativechat.repository;

import com.example.generativechat.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    
    /**
     * Find messages by session ID in chronological order with pagination
     */
    Page<ChatMessage> findBySessionIdOrderByCreatedAtAsc(UUID sessionId, Pageable pageable);
    
    /**
     * Find all messages for a session ordered chronologically
     */
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);
    
    /**
     * Count messages in a session
     */
    long countBySessionId(UUID sessionId);
}
