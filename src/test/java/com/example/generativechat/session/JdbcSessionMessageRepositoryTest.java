package com.example.generativechat.session;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JdbcSessionMessageRepositoryTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private JdbcSessionMessageRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcSessionMessageRepository(jdbcTemplate);
    }

    @Test
    void shouldSaveAllMessages() {
        UUID sessionId = UUID.randomUUID();
        Instant now = Instant.now();
        List<ChatMessageEntity> messages = List.of(
                new ChatMessageEntity(UUID.randomUUID(), sessionId, "USER", "Hello", now),
                new ChatMessageEntity(UUID.randomUUID(), sessionId, "ASSISTANT", "Hi!", now)
        );

        repository.saveAll(messages);

        verify(jdbcTemplate, times(2)).update(
                eq("INSERT INTO chat_message (id, session_id, role, content, created_at) VALUES (?, ?, ?, ?, ?)"),
                any(UUID.class),
                eq(sessionId),
                anyString(),
                anyString(),
                any(Timestamp.class)
        );
    }

    @Test
    void shouldFindBySessionId() {
        UUID sessionId = UUID.randomUUID();
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(sessionId)))
                .thenReturn(List.of());

        List<ChatMessageEntity> result = repository.findBySessionId(sessionId);

        assertThat(result).isEmpty();
    }
}
