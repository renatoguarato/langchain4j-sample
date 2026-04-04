package com.example.generativechat.dto;

public record RagHealthResponse(
        String status,
        boolean databaseReady,
        boolean vectorExtensionReady
) {
}
