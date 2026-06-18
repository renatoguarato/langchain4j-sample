package com.example.generativechat.dto;

import java.util.List;

public record ChatMessageHistoryResponse(
        List<ChatMessageResponse> messages
) {
}
