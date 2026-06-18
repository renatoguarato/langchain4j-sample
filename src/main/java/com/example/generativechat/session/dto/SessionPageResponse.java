package com.example.generativechat.session.dto;

import java.util.List;

public record SessionPageResponse(
        List<SessionResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
