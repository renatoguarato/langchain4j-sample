package com.example.generativechat.dto;

import java.util.List;

public record ChatSessionListResponse(
        List<ChatSessionResponse> sessions,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
}
