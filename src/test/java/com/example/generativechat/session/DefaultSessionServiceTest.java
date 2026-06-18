package com.example.generativechat.session;

import com.example.generativechat.exception.ResourceNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultSessionServiceTest {

    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final SessionMessageRepository messageRepository = mock(SessionMessageRepository.class);
    private DefaultSessionService service;

    @BeforeEach
    void setUp() {
        service = new DefaultSessionService(sessionRepository, messageRepository);
    }

    @Test
    void shouldCreateSessionWithTitle() {
        when(sessionRepository.save(any(ChatSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatSession result = service.create("My session");

        assertThat(result.id()).isNotNull();
        assertThat(result.title()).isEqualTo("My session");
        assertThat(result.createdAt()).isNotNull();
        assertThat(result.updatedAt()).isNotNull();
        verify(sessionRepository).save(any(ChatSession.class));
    }

    @Test
    void shouldCreateSessionWithoutTitle() {
        when(sessionRepository.save(any(ChatSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatSession result = service.create(null);

        assertThat(result.id()).isNotNull();
        assertThat(result.title()).isNull();
    }

    @Test
    void shouldGetExistingSessionById() {
        UUID id = UUID.randomUUID();
        ChatSession session = new ChatSession(id, "Test", Instant.now(), Instant.now());
        when(sessionRepository.findById(id)).thenReturn(Optional.of(session));

        ChatSession result = service.getById(id);

        assertThat(result).isEqualTo(session);
    }

    @Test
    void shouldThrowWhenSessionNotFound() {
        UUID id = UUID.randomUUID();
        when(sessionRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void shouldListAllPaged() {
        ChatSession session = new ChatSession(UUID.randomUUID(), "s1", Instant.now(), Instant.now());
        when(sessionRepository.findAllPaged(0, 20)).thenReturn(List.of(session));
        when(sessionRepository.count()).thenReturn(1L);

        SessionPage result = service.listAll(0, 20);

        assertThat(result.content()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.page()).isEqualTo(0);
        assertThat(result.size()).isEqualTo(20);
    }

    @Test
    void shouldDeleteExistingSession() {
        UUID id = UUID.randomUUID();
        when(sessionRepository.deleteById(id)).thenReturn(1);

        service.delete(id);

        verify(sessionRepository).deleteById(id);
    }

    @Test
    void shouldThrowWhenDeletingNonExistingSession() {
        UUID id = UUID.randomUUID();
        when(sessionRepository.deleteById(id)).thenReturn(0);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldUpdateTitle() {
        UUID id = UUID.randomUUID();
        ChatSession updated = new ChatSession(id, "New Title", Instant.now(), Instant.now());
        when(sessionRepository.updateTitle(id, "New Title")).thenReturn(1);
        when(sessionRepository.findById(id)).thenReturn(Optional.of(updated));

        ChatSession result = service.updateTitle(id, "New Title");

        assertThat(result.title()).isEqualTo("New Title");
    }

    @Test
    void shouldThrowWhenUpdatingNonExistingSession() {
        UUID id = UUID.randomUUID();
        when(sessionRepository.updateTitle(id, "Title")).thenReturn(0);

        assertThatThrownBy(() -> service.updateTitle(id, "Title"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldGetMessagesForExistingSession() {
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession(sessionId, "s", Instant.now(), Instant.now());
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        ChatMessageEntity msg = new ChatMessageEntity(UUID.randomUUID(), sessionId, "USER", "hello", Instant.now());
        when(messageRepository.findBySessionId(sessionId)).thenReturn(List.of(msg));

        List<ChatMessageEntity> result = service.getMessages(sessionId);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().content()).isEqualTo("hello");
    }

    @Test
    void shouldThrowWhenGettingMessagesForNonExistingSession() {
        UUID id = UUID.randomUUID();
        when(sessionRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMessages(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldReturnMessageCount() {
        UUID sessionId = UUID.randomUUID();
        when(sessionRepository.countMessages(sessionId)).thenReturn(5L);

        long count = service.getMessageCount(sessionId);

        assertThat(count).isEqualTo(5);
    }
}
