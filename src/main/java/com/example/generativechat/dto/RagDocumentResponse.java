package com.example.generativechat.dto;

import java.time.Instant;

public record RagDocumentResponse(
        Long id,
        String filename,
        String contentType,
        String source,
        Integer chunkCount,
        Instant createdAt
) {
}
