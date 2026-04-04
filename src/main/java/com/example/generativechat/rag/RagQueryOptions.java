package com.example.generativechat.rag;

public record RagQueryOptions(
        boolean enabled,
        int topK
) {
}
