package com.example.generativechat.dto;

import java.time.Instant;

public record SessionMessageResponse(
        String role,
        String content,
        Instant createdAt
) {
}
