package com.example.generativechat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ChatCompletionRequest(
        @NotEmpty List<@Valid ChatMessageRequest> messages,
        @Valid ChatOptionsRequest options,
        @Valid RagOptionsRequest rag,
        java.util.UUID sessionId
) {
}
