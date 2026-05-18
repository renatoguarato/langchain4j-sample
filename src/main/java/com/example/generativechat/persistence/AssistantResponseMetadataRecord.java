package com.example.generativechat.persistence;

import java.time.Instant;
import java.util.List;

public record AssistantResponseMetadataRecord(
        Long messageId,
        String provider,
        String model,
        String finishReason,
        Integer inputTokens,
        Integer outputTokens,
        Integer totalTokens,
        boolean retrievalUsed,
        List<SourceSnapshotRecord> sources,
        Instant createdAt
) {
}
