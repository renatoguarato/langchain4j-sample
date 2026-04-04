package com.example.generativechat.rag;

import java.util.List;

public record RagContext(
        boolean retrievalUsed,
        List<RagChunk> chunks
) {

    public static RagContext disabled() {
        return new RagContext(false, List.of());
    }
}
