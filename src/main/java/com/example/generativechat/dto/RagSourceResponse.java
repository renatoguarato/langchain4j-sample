package com.example.generativechat.dto;

public record RagSourceResponse(
        Long documentId,
        String filename,
        Integer chunkIndex,
        Double score,
        String contentPreview
) {
}
