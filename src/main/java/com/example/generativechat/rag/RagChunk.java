package com.example.generativechat.rag;

public record RagChunk(
        Long documentId,
        String filename,
        Integer chunkIndex,
        String content,
        Double score
) {
}
