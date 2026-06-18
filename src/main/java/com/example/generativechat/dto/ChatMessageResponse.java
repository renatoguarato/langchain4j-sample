package com.example.generativechat.dto;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ChatMessageResponse(
        UUID id,
        String role,
        String content,
        OffsetDateTime createdAt,
        JsonNode tokenUsage
) {
}
