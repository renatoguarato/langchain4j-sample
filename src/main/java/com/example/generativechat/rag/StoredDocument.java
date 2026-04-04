package com.example.generativechat.rag;

import java.time.Instant;

public record StoredDocument(
        Long id,
        String filename,
        String contentType,
        String source,
        Integer chunkCount,
        Instant createdAt
) {
}
