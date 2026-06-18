package com.example.generativechat.session;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSessionMessageRepository implements SessionMessageRepository {

    private static final RowMapper<ChatMessageEntity> ROW_MAPPER = (rs, rowNum) -> mapRow(rs);

    private final JdbcTemplate jdbcTemplate;

    public JdbcSessionMessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveAll(List<ChatMessageEntity> messages) {
        for (ChatMessageEntity message : messages) {
            jdbcTemplate.update(
                    "INSERT INTO chat_message (id, session_id, role, content, created_at) VALUES (?, ?, ?, ?, ?)",
                    message.id(),
                    message.sessionId(),
                    message.role(),
                    message.content(),
                    Timestamp.from(message.createdAt())
            );
        }
    }

    @Override
    public List<ChatMessageEntity> findBySessionId(UUID sessionId) {
        return jdbcTemplate.query(
                "SELECT id, session_id, role, content, created_at FROM chat_message WHERE session_id = ? ORDER BY created_at ASC",
                ROW_MAPPER,
                sessionId
        );
    }

    private static ChatMessageEntity mapRow(ResultSet rs) throws SQLException {
        return new ChatMessageEntity(
                rs.getObject("id", UUID.class),
                rs.getObject("session_id", UUID.class),
                rs.getString("role"),
                rs.getString("content"),
                rs.getTimestamp("created_at").toInstant()
        );
    }
}
