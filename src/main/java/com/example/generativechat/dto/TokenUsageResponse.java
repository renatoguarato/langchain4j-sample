package com.example.generativechat.dto;

public record TokenUsageResponse(
        Integer inputTokens,
        Integer outputTokens,
        Integer totalTokens
) {
}

