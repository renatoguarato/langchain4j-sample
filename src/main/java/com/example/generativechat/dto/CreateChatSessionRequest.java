package com.example.generativechat.dto;

public record CreateChatSessionRequest(
        String title,
        String description
) {
}
