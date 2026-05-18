package com.example.generativechat.persistence;

import com.example.generativechat.dto.ChatMessageRole;
import java.util.List;
import java.util.UUID;

public interface ConversationMessageRepository {

    ConversationMessageRecord append(
            UUID sessionId,
            ChatMessageRole role,
            String content,
            ConversationMessageStatus status
    );

    void markStatus(Long messageId, ConversationMessageStatus status, String failureReason);

    void saveAssistantMetadata(AssistantResponseMetadataRecord metadata);

    List<ConversationMessageRecord> findBySessionId(UUID sessionId);

    List<AssistantResponseMetadataRecord> findMetadataByMessageIds(List<Long> messageIds);
}
