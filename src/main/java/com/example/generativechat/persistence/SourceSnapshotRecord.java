package com.example.generativechat.persistence;

public record SourceSnapshotRecord(
        Long documentId,
        String filename,
        Integer chunkIndex,
        Double score,
        String contentPreview
) {
}
