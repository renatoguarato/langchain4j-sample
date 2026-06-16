package com.example.generativechat.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChatCompletionResponse(
        String provider,
        String model,
        UUID sessionId,
        String content,
        String finishReason,
        TokenUsageResponse tokenUsage,
        Instant createdAt,
        boolean retrievalUsed,
        List<RagSourceResponse> sources
) {
}
