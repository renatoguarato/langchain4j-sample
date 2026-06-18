package com.example.generativechat.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ChatSessionResponse(
        UUID id,
        String title,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime lastActivityAt
) {
}
