package com.example.generativechat.controller;

import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;
import com.example.generativechat.dto.ChatSessionHistoryResponse;
import com.example.generativechat.dto.ChatSessionMessageResponse;
import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.CreateChatSessionRequest;
import com.example.generativechat.dto.RagSourceResponse;
import com.example.generativechat.dto.TokenUsageResponse;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.service.ChatService;
import com.example.generativechat.service.ConversationSessionService;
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

    @MockBean
    private ConversationSessionService conversationSessionService;

    @Test
    void shouldGenerateChatCompletion() throws Exception {
        ChatCompletionRequest request = new ChatCompletionRequest(
                null,
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Explique SOLID em uma frase")),
                null,
                null
        );
        ChatSessionResponse session = sessionResponse();

        ChatCompletionResponse response = new ChatCompletionResponse(
                "groq",
                "llama-3.1-8b-instant",
                "SOLID e um conjunto de principios para software manutenivel.",
                "STOP",
                new TokenUsageResponse(10, 15, 25),
                Instant.parse("2026-04-04T12:00:00Z"),
                true,
                List.of(new RagSourceResponse(1L, "solid.md", 0, 0.91, "SOLID e um conjunto...")),
                session
        );

        when(chatService.generate(any(ChatCompletionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("groq"))
                .andExpect(jsonPath("$.session.sessionId").value(session.sessionId().toString()))
                .andExpect(jsonPath("$.content").value("SOLID e um conjunto de principios para software manutenivel."));
    }

    @Test
    void shouldGenerateChatCompletionWithSessionId() throws Exception {
        ChatSessionResponse session = sessionResponse();
        ChatCompletionRequest request = new ChatCompletionRequest(
                session.sessionId(),
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Qual e meu nome?")),
                null,
                null
        );
        when(chatService.generate(any(ChatCompletionRequest.class))).thenReturn(new ChatCompletionResponse(
                "groq",
                "llama-3.1-8b-instant",
                "Seu nome e Ana.",
                "STOP",
                null,
                Instant.parse("2026-04-04T12:00:00Z"),
                false,
                List.of(),
                session
        ));

        mockMvc.perform(post("/api/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.session.sessionId").value(session.sessionId().toString()))
                .andExpect(jsonPath("$.content").value("Seu nome e Ana."));
    }

    @Test
    void shouldCreateChatSession() throws Exception {
        ChatSessionResponse response = sessionResponse();
        when(conversationSessionService.create("Support")).thenReturn(response);

        mockMvc.perform(post("/api/v1/chat/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateChatSessionRequest("Support"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").value(response.sessionId().toString()))
                .andExpect(jsonPath("$.messageCount").value(0));
    }

    @Test
    void shouldReturnChatSession() throws Exception {
        ChatSessionResponse response = sessionResponse();
        when(conversationSessionService.get(response.sessionId())).thenReturn(response);

        mockMvc.perform(get("/api/v1/chat/sessions/{sessionId}", response.sessionId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(response.sessionId().toString()));
    }

    @Test
    void shouldReturnChatSessionHistory() throws Exception {
        ChatSessionResponse session = sessionResponse();
        when(conversationSessionService.history(session.sessionId())).thenReturn(new ChatSessionHistoryResponse(
                session,
                List.of(
                        new ChatSessionMessageResponse(ChatMessageRole.USER, "Meu nome e Ana", 1, "COMPLETED", null,
                                Instant.parse("2026-04-04T12:00:00Z"), null, List.of()),
                        new ChatSessionMessageResponse(ChatMessageRole.ASSISTANT, "Ola Ana", 2, "COMPLETED", null,
                                Instant.parse("2026-04-04T12:00:01Z"), false, List.of())
                )
        ));

        mockMvc.perform(get("/api/v1/chat/sessions/{sessionId}/messages", session.sessionId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].content").value("Meu nome e Ana"))
                .andExpect(jsonPath("$.messages[1].sequenceNumber").value(2));
    }

    @Test
    void shouldReturnNotFoundForUnknownSession() throws Exception {
        UUID sessionId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        when(conversationSessionService.history(sessionId)).thenThrow(new ResourceNotFoundException("Sessao nao encontrada"));

        mockMvc.perform(get("/api/v1/chat/sessions/{sessionId}/messages", sessionId))
                .andExpect(status().isNotFound());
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

    private ChatSessionResponse sessionResponse() {
        return new ChatSessionResponse(
                UUID.fromString("11111111-1111-4111-8111-111111111111"),
                "ACTIVE",
                "Support",
                Instant.parse("2026-04-04T12:00:00Z"),
                Instant.parse("2026-04-04T12:00:00Z"),
                0
        );
    }
}
