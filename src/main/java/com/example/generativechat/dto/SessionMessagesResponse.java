package com.example.generativechat.dto;

import java.util.List;
import java.util.UUID;

public record SessionMessagesResponse(
        UUID sessionId,
        List<SessionMessageResponse> messages
) {
}
