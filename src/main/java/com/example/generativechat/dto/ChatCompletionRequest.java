package com.example.generativechat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record ChatCompletionRequest(
        @NotEmpty List<@Valid ChatMessageRequest> messages,
        @Valid ChatOptionsRequest options,
        @Valid RagOptionsRequest rag,
        UUID sessionId
) {
}
