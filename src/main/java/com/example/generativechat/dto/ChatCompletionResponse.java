package com.example.generativechat.dto;

import java.time.Instant;

public record ChatCompletionResponse(
        String provider,
        String model,
        String content,
        String finishReason,
        TokenUsageResponse tokenUsage,
        Instant createdAt,
        boolean retrievalUsed,
        java.util.List<RagSourceResponse> sources,
        ChatSessionResponse session
) {
}
