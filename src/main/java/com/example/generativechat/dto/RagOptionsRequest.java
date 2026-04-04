package com.example.generativechat.dto;

import jakarta.validation.constraints.Min;

public record RagOptionsRequest(
        Boolean enabled,
        @Min(1) Integer topK
) {
}
