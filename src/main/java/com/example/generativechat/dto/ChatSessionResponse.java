package com.example.generativechat.dto;

import java.time.Instant;
import java.util.UUID;

public record ChatSessionResponse(
        UUID sessionId,
        String status,
        String title,
        Instant createdAt,
        Instant updatedAt,
        long messageCount
) {
}
