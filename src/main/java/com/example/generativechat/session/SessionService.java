package com.example.generativechat.session;

import com.example.generativechat.dto.ChatMessageRequest;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    private final SessionRepository repository;

    public SessionService(SessionRepository repository) {
        this.repository = repository;
    }

    public String createSession() {
        return repository.createSession();
    }

    public boolean exists(String sessionId) {
        if (sessionId == null) return false;
        return repository.existsSession(sessionId);
    }

    public void updateLastUsed(String sessionId) {
        repository.updateLastUsed(sessionId);
    }

    public void persistMessages(String sessionId, List<ChatMessageRequest> messages) {
        for (ChatMessageRequest m : messages) {
            repository.saveMessage(sessionId, m.role().name(), m.content());
        }
    }
}
