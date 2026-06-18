package com.example.generativechat.service;

import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.entity.ChatSession;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.repository.ChatSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChatSessionServiceTest {

    private ChatSessionRepository sessionRepository;
    private ChatMessageMapper mapper;
    private ChatSessionService service;

    @BeforeEach
    void setUp() {
        sessionRepository = mock(ChatSessionRepository.class);
        mapper = new ChatMessageMapper();
        service = new DefaultChatSessionService(sessionRepository, mapper);
    }

    @Test
    void testCreateSession() {
        // When
        ChatSessionResponse response = service.createSession("Test Session", "Test Description");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull();
        assertThat(response.title()).isEqualTo("Test Session");
        assertThat(response.description()).isEqualTo("Test Description");
        assertThat(response.createdAt()).isNotNull();
        assertThat(response.lastActivityAt()).isNotNull();
        verify(sessionRepository).save(any(ChatSession.class));
    }

    @Test
    void testGetSessionSuccess() {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession("Test", "Description");
        session.setId(sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // When
        ChatSessionResponse response = service.getSession(sessionId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(sessionId);
        assertThat(response.title()).isEqualTo("Test");
    }

    @Test
    void testGetSessionNotFound() {
        // Given
        UUID sessionId = UUID.randomUUID();
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getSession(sessionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Session not found");
    }

    @Test
    void testListSessions() {
        // Given
        ChatSession session1 = new ChatSession("Session 1", "Desc 1");
        ChatSession session2 = new ChatSession("Session 2", "Desc 2");
        Page<ChatSession> sessionPage = new PageImpl<>(List.of(session1, session2), PageRequest.of(0, 10), 2);
        when(sessionRepository.findAll(any(Pageable.class))).thenReturn(sessionPage);

        // When
        Page<ChatSessionResponse> result = service.listSessions(PageRequest.of(0, 10));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    void testDeleteSessionSuccess() {
        // Given
        UUID sessionId = UUID.randomUUID();
        when(sessionRepository.existsById(sessionId)).thenReturn(true);

        // When
        service.deleteSession(sessionId);

        // Then
        verify(sessionRepository).deleteById(sessionId);
    }

    @Test
    void testDeleteSessionNotFound() {
        // Given
        UUID sessionId = UUID.randomUUID();
        when(sessionRepository.existsById(sessionId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteSession(sessionId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void testUpdateLastActivity() {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession("Test", "Description");
        session.setId(sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // When
        service.updateLastActivity(sessionId);

        // Then
        verify(sessionRepository).save(any(ChatSession.class));
    }
}
