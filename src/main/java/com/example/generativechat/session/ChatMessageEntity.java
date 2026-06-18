package com.example.generativechat.session;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageEntity(
        UUID id,
        UUID sessionId,
        String role,
        String content,
        Instant createdAt
) {
}
