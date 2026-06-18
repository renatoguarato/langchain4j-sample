package com.example.generativechat.session;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSessionRepository implements SessionRepository {

    private static final RowMapper<ChatSession> ROW_MAPPER = (rs, rowNum) -> mapRow(rs);

    private final JdbcTemplate jdbcTemplate;

    public JdbcSessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ChatSession save(ChatSession session) {
        jdbcTemplate.update(
                "INSERT INTO chat_session (id, title, created_at, updated_at) VALUES (?, ?, ?, ?)",
                session.id(),
                session.title(),
                Timestamp.from(session.createdAt()),
                Timestamp.from(session.updatedAt())
        );
        return session;
    }

    @Override
    public Optional<ChatSession> findById(UUID id) {
        try {
            ChatSession session = jdbcTemplate.queryForObject(
                    "SELECT id, title, created_at, updated_at FROM chat_session WHERE id = ?",
                    ROW_MAPPER,
                    id
            );
            return Optional.ofNullable(session);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<ChatSession> findAllPaged(int offset, int limit) {
        return jdbcTemplate.query(
                "SELECT id, title, created_at, updated_at FROM chat_session ORDER BY updated_at DESC LIMIT ? OFFSET ?",
                ROW_MAPPER,
                limit,
                offset
        );
    }

    @Override
    public long count() {
        Long result = jdbcTemplate.queryForObject("SELECT count(*) FROM chat_session", Long.class);
        return result != null ? result : 0;
    }

    @Override
    public int deleteById(UUID id) {
        return jdbcTemplate.update("DELETE FROM chat_session WHERE id = ?", id);
    }

    @Override
    public int updateTitle(UUID id, String title) {
        return jdbcTemplate.update(
                "UPDATE chat_session SET title = ?, updated_at = ? WHERE id = ?",
                title,
                Timestamp.from(Instant.now()),
                id
        );
    }

    @Override
    public long countMessages(UUID sessionId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM chat_message WHERE session_id = ?",
                Long.class,
                sessionId
        );
        return result != null ? result : 0;
    }

    @Override
    public void updateTimestamp(UUID id) {
        jdbcTemplate.update(
                "UPDATE chat_session SET updated_at = ? WHERE id = ?",
                Timestamp.from(Instant.now()),
                id
        );
    }

    private static ChatSession mapRow(ResultSet rs) throws SQLException {
        return new ChatSession(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant()
        );
    }
}
