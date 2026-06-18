package com.example.generativechat.service;

import com.example.generativechat.dto.ChatSessionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface ChatSessionService {
    
    /**
     * Create a new chat session
     */
    ChatSessionResponse createSession(String title, String description);
    
    /**
     * Get session by ID
     */
    ChatSessionResponse getSession(UUID sessionId);
    
    /**
     * List all sessions with pagination
     */
    Page<ChatSessionResponse> listSessions(Pageable pageable);
    
    /**
     * Delete a session and all associated messages
     */
    void deleteSession(UUID sessionId);
    
    /**
     * Update session's last activity timestamp
     */
    void updateLastActivity(UUID sessionId);
}
