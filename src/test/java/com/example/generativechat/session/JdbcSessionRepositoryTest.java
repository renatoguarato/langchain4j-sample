package com.example.generativechat.session;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JdbcSessionRepositoryTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private JdbcSessionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcSessionRepository(jdbcTemplate);
    }

    @Test
    void shouldSaveSession() {
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        ChatSession session = new ChatSession(id, "Test Session", now, now);

        ChatSession result = repository.save(session);

        verify(jdbcTemplate).update(
                eq("INSERT INTO chat_session (id, title, created_at, updated_at) VALUES (?, ?, ?, ?)"),
                eq(id),
                eq("Test Session"),
                eq(Timestamp.from(now)),
                eq(Timestamp.from(now))
        );
        assertThat(result).isEqualTo(session);
    }

    @Test
    void shouldReturnEmptyWhenSessionNotFound() {
        UUID id = UUID.randomUUID();
        when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(id)))
                .thenThrow(new EmptyResultDataAccessException(1));

        Optional<ChatSession> result = repository.findById(id);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldDeleteSession() {
        UUID id = UUID.randomUUID();
        when(jdbcTemplate.update("DELETE FROM chat_session WHERE id = ?", id)).thenReturn(1);

        int result = repository.deleteById(id);

        assertThat(result).isEqualTo(1);
    }

    @Test
    void shouldReturnZeroWhenDeletingNonExistingSession() {
        UUID id = UUID.randomUUID();
        when(jdbcTemplate.update("DELETE FROM chat_session WHERE id = ?", id)).thenReturn(0);

        int result = repository.deleteById(id);

        assertThat(result).isEqualTo(0);
    }

    @Test
    void shouldCountSessions() {
        when(jdbcTemplate.queryForObject("SELECT count(*) FROM chat_session", Long.class)).thenReturn(5L);

        long count = repository.count();

        assertThat(count).isEqualTo(5);
    }

    @Test
    void shouldCountMessages() {
        UUID sessionId = UUID.randomUUID();
        when(jdbcTemplate.queryForObject(
                eq("SELECT count(*) FROM chat_message WHERE session_id = ?"),
                eq(Long.class),
                eq(sessionId)
        )).thenReturn(3L);

        long count = repository.countMessages(sessionId);

        assertThat(count).isEqualTo(3);
    }

    @Test
    void shouldUpdateTitle() {
        UUID id = UUID.randomUUID();
        when(jdbcTemplate.update(anyString(), eq("New Title"), any(Timestamp.class), eq(id))).thenReturn(1);

        int result = repository.updateTitle(id, "New Title");

        assertThat(result).isEqualTo(1);
    }
}
