package com.example.generativechat.dto;

import java.time.Instant;
import java.util.List;

public record ChatSessionMessageResponse(
        ChatMessageRole role,
        String content,
        int sequenceNumber,
        String status,
        String failureReason,
        Instant createdAt,
        Boolean retrievalUsed,
        List<RagSourceResponse> sources
) {
}
