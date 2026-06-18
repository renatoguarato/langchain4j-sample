package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.dto.ChatMessageResponse;
import com.example.generativechat.entity.ChatMessage;
import com.example.generativechat.entity.ChatSession;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.repository.ChatMessageRepository;
import com.example.generativechat.repository.ChatSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChatMessageServiceTest {

    private ChatMessageRepository messageRepository;
    private ChatSessionRepository sessionRepository;
    private ChatMessageMapper mapper;
    private ChatMessageService service;
    private AiProperties aiProperties;

    @BeforeEach
    void setUp() {
        messageRepository = mock(ChatMessageRepository.class);
        sessionRepository = mock(ChatSessionRepository.class);
        mapper = new ChatMessageMapper();
        aiProperties = new AiProperties();
        service = new DefaultChatMessageService(messageRepository, sessionRepository, mapper, aiProperties);
    }

    @Test
    void testSaveMessage() {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession("Test", "Description");
        session.setId(sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        ChatMessage savedMessage = new ChatMessage(session, "user", "Hello");
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(savedMessage);

        // When
        ChatMessageResponse response = service.saveMessage(sessionId, "user", "Hello", null);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.role()).isEqualTo("user");
        assertThat(response.content()).isEqualTo("Hello");
        verify(messageRepository).save(any(ChatMessage.class));
    }

    @Test
    void testSaveMessageSessionNotFound() {
        // Given
        UUID sessionId = UUID.randomUUID();
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.saveMessage(sessionId, "user", "Hello", null))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void testGetMessageHistory() {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession("Test", "Description");
        session.setId(sessionId);

        ChatMessage msg1 = new ChatMessage(session, "user", "Hello");
        ChatMessage msg2 = new ChatMessage(session, "assistant", "Hi there!");
        
        when(messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId))
                .thenReturn(List.of(msg1, msg2));

        // When
        List<ChatMessageResponse> responses = service.getMessageHistory(sessionId, 50);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).role()).isEqualTo("user");
        assertThat(responses.get(1).role()).isEqualTo("assistant");
    }

    @Test
    void testGetMessageHistoryWithLimit() {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession("Test", "Description");
        session.setId(sessionId);

        List<ChatMessage> messages = new java.util.ArrayList<>();
        for (int i = 0; i < 100; i++) {
            messages.add(new ChatMessage(session, "user", "Message " + i));
        }

        when(messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId)).thenReturn(messages);

        // When
        List<ChatMessageResponse> responses = service.getMessageHistory(sessionId, 50);

        // Then
        assertThat(responses).hasSize(50);
        assertThat(responses.get(0).content()).isEqualTo("Message 50"); // Last 50 messages
    }

    @Test
    void testGetAllMessages() {
        // Given
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession("Test", "Description");
        session.setId(sessionId);

        ChatMessage msg1 = new ChatMessage(session, "user", "Hello");
        ChatMessage msg2 = new ChatMessage(session, "assistant", "Hi!");

        when(messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId))
                .thenReturn(List.of(msg1, msg2));

        // When
        List<ChatMessageResponse> responses = service.getAllMessages(sessionId);

        // Then
        assertThat(responses).hasSize(2);
    }

    @Test
    void testDeleteMessages() {
        // Given
        UUID sessionId = UUID.randomUUID();

        // When & Then - should not throw
        service.deleteMessages(sessionId);
        // No assertion needed - cascade delete is handled by database
    }
}
