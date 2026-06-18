package com.example.generativechat.session.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateSessionRequest(
        @NotBlank String title
) {
}
