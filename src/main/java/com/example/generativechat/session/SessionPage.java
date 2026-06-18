package com.example.generativechat.session;

import java.util.List;

public record SessionPage(
        List<ChatSession> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
