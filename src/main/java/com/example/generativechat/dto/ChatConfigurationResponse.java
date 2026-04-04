package com.example.generativechat.dto;

import java.util.List;

public record ChatConfigurationResponse(
        String provider,
        String baseUrl,
        String defaultModel,
        Double defaultTemperature,
        Double defaultTopP,
        Integer defaultMaxTokens,
        List<String> allowedOrigins,
        boolean ragEnabled,
        boolean defaultUseRetrieval,
        Integer defaultTopK,
        String embeddingModel
) {
}
