package com.example.generativechat.session;

import java.util.List;
import java.util.UUID;

public interface SessionMessageRepository {

    void saveAll(List<ChatMessageEntity> messages);

    List<ChatMessageEntity> findBySessionId(UUID sessionId);
}
