package com.example.generativechat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChatMessageRequest(
        @NotNull ChatMessageRole role,
        @NotBlank String content
) {
}

