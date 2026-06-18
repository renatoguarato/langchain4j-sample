package com.example.generativechat.controller;

import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.RagSourceResponse;
import com.example.generativechat.dto.TokenUsageResponse;
import com.example.generativechat.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatService chatService;

    @Test
    void shouldGenerateChatCompletion() throws Exception {
        ChatCompletionRequest request = new ChatCompletionRequest(
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Explique SOLID em uma frase")),
                null,
                null,
                null
        );

        ChatCompletionResponse response = new ChatCompletionResponse(
                "groq",
                "llama-3.1-8b-instant",
                "SOLID e um conjunto de principios para software manutenivel.",
                "STOP",
                new TokenUsageResponse(10, 15, 25),
                Instant.parse("2026-04-04T12:00:00Z"),
                true,
                List.of(new RagSourceResponse(1L, "solid.md", 0, 0.91, "SOLID e um conjunto...")),
                null
        );


        when(chatService.generate(any(ChatCompletionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("groq"))
                .andExpect(jsonPath("$.content").value("SOLID e um conjunto de principios para software manutenivel."));
    }

    @Test
    void shouldReturnConfiguration() throws Exception {
        when(chatService.getConfiguration()).thenReturn(new ChatConfigurationResponse(
                "groq",
                "https://api.groq.com/openai/v1",
                "llama-3.1-8b-instant",
                0.7,
                1.0,
                1024,
                List.of("*"),
                true,
                true,
                4,
                "nomic-embed-text"
        ));

        mockMvc.perform(get("/api/v1/chat/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultModel").value("llama-3.1-8b-instant"))
                .andExpect(jsonPath("$.ragEnabled").value(true));
    }
}
