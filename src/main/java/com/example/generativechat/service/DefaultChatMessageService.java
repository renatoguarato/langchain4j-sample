package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.dto.ChatMessageResponse;
import com.example.generativechat.entity.ChatMessage;
import com.example.generativechat.entity.ChatSession;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.repository.ChatMessageRepository;
import com.example.generativechat.repository.ChatSessionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class DefaultChatMessageService implements ChatMessageService {
    
    private final ChatMessageRepository messageRepository;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageMapper mapper;
    private final AiProperties aiProperties;
    
    public DefaultChatMessageService(
            ChatMessageRepository messageRepository,
            ChatSessionRepository sessionRepository,
            ChatMessageMapper mapper,
            AiProperties aiProperties) {
        this.messageRepository = messageRepository;
        this.sessionRepository = sessionRepository;
        this.mapper = mapper;
        this.aiProperties = aiProperties;
    }
    
    @Override
    @Transactional
    public ChatMessageResponse saveMessage(UUID sessionId, String role, String content, JsonNode tokenUsage) {
        ChatSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
        
        ChatMessage message = new ChatMessage(session, role, content, tokenUsage);
        ChatMessage saved = messageRepository.save(message);
        
        return mapper.toMessageResponse(saved);
    }
    
    @Override
    public List<ChatMessageResponse> getMessageHistory(UUID sessionId, int limit) {
        List<ChatMessage> messages = messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        
        // If history is larger than limit, return only the last 'limit' messages
        if (messages.size() > limit) {
            messages = messages.subList(messages.size() - limit, messages.size());
        }
        
        return messages.stream()
                .map(mapper::toMessageResponse)
                .toList();
    }

    @Override
    public List<ChatMessageResponse> getAllMessages(UUID sessionId) {
        List<ChatMessage> messages = messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        return messages.stream()
                .map(mapper::toMessageResponse)
                .toList();
    }
    
    @Override
    @Transactional
    public void deleteMessages(UUID sessionId) {
        // Messages are automatically deleted when session is deleted due to cascade
        // This method is here for explicit cleanup if needed
    }
}
