package com.example.generativechat.service;

import com.example.generativechat.dto.ChatSessionHistoryResponse;
import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.persistence.ConversationSessionRecord;
import java.util.UUID;

public interface ConversationSessionService {

    ChatSessionResponse create(String title);

    ChatSessionResponse get(UUID sessionId);

    ChatSessionHistoryResponse history(UUID sessionId);

    ConversationSessionRecord requireSession(UUID sessionId);
}
