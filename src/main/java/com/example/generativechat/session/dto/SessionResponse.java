package com.example.generativechat.session.dto;

import java.time.Instant;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        String title,
        Instant createdAt,
        Instant updatedAt,
        long messageCount
) {
}
