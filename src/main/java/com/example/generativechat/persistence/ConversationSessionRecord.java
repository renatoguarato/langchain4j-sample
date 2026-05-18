package com.example.generativechat.persistence;

import java.time.Instant;
import java.util.UUID;

public record ConversationSessionRecord(
        UUID id,
        ConversationSessionStatus status,
        String title,
        Instant createdAt,
        Instant updatedAt,
        long messageCount
) {
}
