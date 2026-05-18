package com.example.generativechat.service;

import com.example.generativechat.dto.ChatSessionHistoryResponse;
import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.mapper.ConversationSessionMapper;
import com.example.generativechat.persistence.ConversationMessageRepository;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationSessionRecord;
import com.example.generativechat.persistence.ConversationSessionRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DefaultConversationSessionService implements ConversationSessionService {

    private final ConversationSessionRepository sessionRepository;
    private final ConversationMessageRepository messageRepository;
    private final ConversationSessionMapper mapper;

    public DefaultConversationSessionService(
            ConversationSessionRepository sessionRepository,
            ConversationMessageRepository messageRepository,
            ConversationSessionMapper mapper
    ) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.mapper = mapper;
    }

    @Override
    public ChatSessionResponse create(String title) {
        String normalizedTitle = StringUtils.hasText(title) ? title.trim() : null;
        return mapper.toSessionResponse(sessionRepository.create(normalizedTitle));
    }

    @Override
    public ChatSessionResponse get(UUID sessionId) {
        return mapper.toSessionResponse(requireSession(sessionId));
    }

    @Override
    public ChatSessionHistoryResponse history(UUID sessionId) {
        ConversationSessionRecord session = requireSession(sessionId);
        List<ConversationMessageRecord> messages = messageRepository.findBySessionId(sessionId);
        List<Long> assistantMessageIds = messages.stream()
                .filter(message -> message.id() != null)
                .map(ConversationMessageRecord::id)
                .toList();
        return mapper.toHistoryResponse(
                session,
                messages,
                messageRepository.findMetadataByMessageIds(assistantMessageIds)
        );
    }

    @Override
    public ConversationSessionRecord requireSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Sessao de conversa nao encontrada: " + sessionId));
    }
}
