package com.example.generativechat.session;

import com.example.generativechat.exception.ResourceNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DefaultSessionService implements SessionService {

    private final SessionRepository sessionRepository;
    private final SessionMessageRepository messageRepository;

    public DefaultSessionService(SessionRepository sessionRepository, SessionMessageRepository messageRepository) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public ChatSession create(String title) {
        Instant now = Instant.now();
        ChatSession session = new ChatSession(UUID.randomUUID(), title, now, now);
        return sessionRepository.save(session);
    }

    @Override
    public ChatSession getById(UUID id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + id));
    }

    @Override
    public SessionPage listAll(int page, int size) {
        int offset = page * size;
        List<ChatSession> content = sessionRepository.findAllPaged(offset, size);
        long totalElements = sessionRepository.count();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new SessionPage(content, page, size, totalElements, totalPages);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        int deleted = sessionRepository.deleteById(id);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Session not found: " + id);
        }
    }

    @Override
    @Transactional
    public ChatSession updateTitle(UUID id, String title) {
        int updated = sessionRepository.updateTitle(id, title);
        if (updated == 0) {
            throw new ResourceNotFoundException("Session not found: " + id);
        }
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + id));
    }

    @Override
    public List<ChatMessageEntity> getMessages(UUID sessionId) {
        sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
        return messageRepository.findBySessionId(sessionId);
    }

    @Override
    public long getMessageCount(UUID sessionId) {
        return sessionRepository.countMessages(sessionId);
    }
}
