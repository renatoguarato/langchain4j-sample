package com.example.generativechat.persistence;

import com.example.generativechat.dto.ChatMessageRole;
import java.time.Instant;
import java.util.UUID;

public record ConversationMessageRecord(
        Long id,
        UUID sessionId,
        int sequenceNumber,
        ChatMessageRole role,
        String content,
        ConversationMessageStatus status,
        String failureReason,
        Instant createdAt
) {
}
