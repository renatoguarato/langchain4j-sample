package com.example.generativechat.controller;

import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.dto.ChatMessageResponse;
import com.example.generativechat.dto.CreateChatSessionRequest;
import com.example.generativechat.service.ChatSessionService;
import com.example.generativechat.service.ChatMessageService;
import com.example.generativechat.service.ChatService;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChatController.class)
class ChatSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatService chatService;

    @MockBean
    private ChatSessionService chatSessionService;

    @MockBean
    private ChatMessageService chatMessageService;

    @Test
    void shouldCreateSession() throws Exception {
        // Given
        UUID sessionId = UUID.randomUUID();
        CreateChatSessionRequest request = new CreateChatSessionRequest("Test Session", "Test Description");
        ChatSessionResponse response = new ChatSessionResponse(
                sessionId,
                "Test Session",
                "Test Description",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );
        when(chatSessionService.createSession("Test Session", "Test Description")).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/chat/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(sessionId.toString()))
                .andExpect(jsonPath("$.title").value("Test Session"));
    }

    @Test
    void shouldGetSession() throws Exception {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSessionResponse response = new ChatSessionResponse(
                sessionId,
                "Test Session",
                null,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );
        when(chatSessionService.getSession(sessionId)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/v1/chat/sessions/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sessionId.toString()))
                .andExpect(jsonPath("$.title").value("Test Session"));
    }

    @Test
    void shouldGetSessionNotFound() throws Exception {
        // Given
        UUID sessionId = UUID.randomUUID();
        when(chatSessionService.getSession(sessionId))
                .thenThrow(new ResourceNotFoundException("Session not found"));

        // When & Then
        mockMvc.perform(get("/api/v1/chat/sessions/{sessionId}", sessionId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("not found")));
    }

    @Test
    void shouldListSessions() throws Exception {
        // Given
        UUID sessionId1 = UUID.randomUUID();
        UUID sessionId2 = UUID.randomUUID();
        ChatSessionResponse session1 = new ChatSessionResponse(sessionId1, "Session 1", null, OffsetDateTime.now(), OffsetDateTime.now());
        ChatSessionResponse session2 = new ChatSessionResponse(sessionId2, "Session 2", null, OffsetDateTime.now(), OffsetDateTime.now());
        
        Page<ChatSessionResponse> page = new PageImpl<>(
                List.of(session1, session2),
                PageRequest.of(0, 10),
                2
        );
        when(chatSessionService.listSessions(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/v1/chat/sessions?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessions", hasSize(2)))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    void shouldDeleteSession() throws Exception {
        // Given
        UUID sessionId = UUID.randomUUID();
        doNothing().when(chatSessionService).deleteSession(sessionId);

        // When & Then
        mockMvc.perform(delete("/api/v1/chat/sessions/{sessionId}", sessionId))
                .andExpect(status().isNoContent());
        
        verify(chatSessionService).deleteSession(sessionId);
    }

    @Test
    void shouldGetSessionMessages() throws Exception {
        // Given
        UUID sessionId = UUID.randomUUID();
        UUID msgId1 = UUID.randomUUID();
        UUID msgId2 = UUID.randomUUID();
        
        ChatMessageResponse msg1 = new ChatMessageResponse(msgId1, "user", "Hello", OffsetDateTime.now(), null);
        ChatMessageResponse msg2 = new ChatMessageResponse(msgId2, "assistant", "Hi there!", OffsetDateTime.now(), null);
        
        when(chatMessageService.getAllMessages(sessionId)).thenReturn(List.of(msg1, msg2));

        // When & Then
        mockMvc.perform(get("/api/v1/chat/sessions/{sessionId}/messages", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages", hasSize(2)))
                .andExpect(jsonPath("$.messages[0].role").value("user"))
                .andExpect(jsonPath("$.messages[1].role").value("assistant"));
    }
}
