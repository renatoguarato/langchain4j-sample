package com.example.generativechat.service;

import com.example.generativechat.dto.ChatMessageResponse;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.UUID;

public interface ChatMessageService {
    
    /**
     * Save a message to a session
     */
    ChatMessageResponse saveMessage(UUID sessionId, String role, String content, JsonNode tokenUsage);
    
    /**
     * Get message history for a session with limit
     */
    List<ChatMessageResponse> getMessageHistory(UUID sessionId, int limit);
    
    /**
     * Get all messages for a session
     */
    List<ChatMessageResponse> getAllMessages(UUID sessionId);
    
    /**
     * Delete all messages for a session (cascaded when session is deleted)
     */
    void deleteMessages(UUID sessionId);
}
