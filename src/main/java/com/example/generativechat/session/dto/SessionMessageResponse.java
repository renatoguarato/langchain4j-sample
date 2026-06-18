package com.example.generativechat.session.dto;

import java.time.Instant;
import java.util.UUID;

public record SessionMessageResponse(
        UUID id,
        String role,
        String content,
        Instant createdAt
) {
}
