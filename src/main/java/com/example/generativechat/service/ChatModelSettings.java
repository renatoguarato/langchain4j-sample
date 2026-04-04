package com.example.generativechat.service;

public record ChatModelSettings(
        String provider,
        String baseUrl,
        String apiKey,
        String model,
        Double temperature,
        Double topP,
        Integer maxTokens,
        Integer maxRetries,
        boolean logRequests,
        boolean logResponses
) {
}

