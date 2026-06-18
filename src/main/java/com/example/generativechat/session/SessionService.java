package com.example.generativechat.session;

import java.util.List;
import java.util.UUID;

public interface SessionService {

    ChatSession create(String title);

    ChatSession getById(UUID id);

    SessionPage listAll(int page, int size);

    void delete(UUID id);

    ChatSession updateTitle(UUID id, String title);

    List<ChatMessageEntity> getMessages(UUID sessionId);

    long getMessageCount(UUID sessionId);
}
