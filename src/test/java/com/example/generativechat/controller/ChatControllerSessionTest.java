package com.example.generativechat.controller;

import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.TokenUsageResponse;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerSessionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatService chatService;

    @Test
    void shouldReturnCompletionWithSessionId() throws Exception {
        UUID sessionId = UUID.randomUUID();
        ChatCompletionRequest request = new ChatCompletionRequest(
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Continue our chat")),
                null,
                null,
                sessionId
        );

        ChatCompletionResponse response = new ChatCompletionResponse(
                "groq",
                "llama-3.1-8b-instant",
                "Sure, continuing from where we left off.",
                "STOP",
                new TokenUsageResponse(20, 30, 50),
                Instant.now(),
                false,
                List.of(),
                sessionId
        );

        when(chatService.generate(any(ChatCompletionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionId.toString()))
                .andExpect(jsonPath("$.content").value("Sure, continuing from where we left off."));
    }

    @Test
    void shouldReturn404ForNonExistingSessionId() throws Exception {
        UUID sessionId = UUID.randomUUID();
        ChatCompletionRequest request = new ChatCompletionRequest(
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Hello")),
                null,
                null,
                sessionId
        );

        when(chatService.generate(any(ChatCompletionRequest.class)))
                .thenThrow(new ResourceNotFoundException("Session not found: " + sessionId));

        mockMvc.perform(post("/api/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldWorkWithoutSessionIdBackwardCompatible() throws Exception {
        ChatCompletionRequest request = new ChatCompletionRequest(
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Stateless request")),
                null,
                null,
                null
        );

        ChatCompletionResponse response = new ChatCompletionResponse(
                "groq",
                "llama-3.1-8b-instant",
                "Stateless response",
                "STOP",
                new TokenUsageResponse(5, 10, 15),
                Instant.now(),
                false,
                List.of(),
                null
        );

        when(chatService.generate(any(ChatCompletionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").doesNotExist())
                .andExpect(jsonPath("$.content").value("Stateless response"));
    }
}
