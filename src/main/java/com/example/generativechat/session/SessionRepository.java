package com.example.generativechat.session;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository {

    ChatSession save(ChatSession session);

    Optional<ChatSession> findById(UUID id);

    List<ChatSession> findAllPaged(int offset, int limit);

    long count();

    int deleteById(UUID id);

    int updateTitle(UUID id, String title);

    long countMessages(UUID sessionId);

    void updateTimestamp(UUID id);
}
