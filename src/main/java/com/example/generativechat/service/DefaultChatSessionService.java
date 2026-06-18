package com.example.generativechat.service;

import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.entity.ChatSession;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.repository.ChatSessionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class DefaultChatSessionService implements ChatSessionService {
    
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageMapper mapper;
    
    public DefaultChatSessionService(ChatSessionRepository sessionRepository, ChatMessageMapper mapper) {
        this.sessionRepository = sessionRepository;
        this.mapper = mapper;
    }
    
    @Override
    @Transactional
    public ChatSessionResponse createSession(String title, String description) {
        ChatSession session = new ChatSession(title, description);
        ChatSession saved = sessionRepository.save(session);
        return mapper.toSessionResponse(saved);
    }
    
    @Override
    public ChatSessionResponse getSession(UUID sessionId) {
        ChatSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
        return mapper.toSessionResponse(session);
    }
    
    @Override
    public Page<ChatSessionResponse> listSessions(Pageable pageable) {
        return sessionRepository.findAll(pageable)
                .map(mapper::toSessionResponse);
    }
    
    @Override
    @Transactional
    public void deleteSession(UUID sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new ResourceNotFoundException("Session not found: " + sessionId);
        }
        sessionRepository.deleteById(sessionId);
    }
    
    @Override
    @Transactional
    public void updateLastActivity(UUID sessionId) {
        ChatSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
        session.setLastActivityAt(OffsetDateTime.now());
        sessionRepository.save(session);
    }
}
