package com.example.generativechat.dto;

import java.util.List;

public record ChatSessionHistoryResponse(
        ChatSessionResponse session,
        List<ChatSessionMessageResponse> messages
) {
}
