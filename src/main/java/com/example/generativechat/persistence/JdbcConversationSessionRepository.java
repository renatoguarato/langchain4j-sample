package com.example.generativechat.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcConversationSessionRepository implements ConversationSessionRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcConversationSessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ConversationSessionRecord create(String title) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbcTemplate.update("""
                insert into conversation_session (id, status, title, created_at, updated_at)
                values (?, ?, ?, ?, ?)
                """, id, ConversationSessionStatus.ACTIVE.name(), title, Timestamp.from(now), Timestamp.from(now));
        return findById(id).orElseThrow();
    }

    @Override
    public Optional<ConversationSessionRecord> findById(UUID id) {
        return jdbcTemplate.query("""
                select s.id, s.status, s.title, s.created_at, s.updated_at, count(m.id) as message_count
                from conversation_session s
                left join conversation_message m on m.session_id = s.id
                where s.id = ?
                group by s.id, s.status, s.title, s.created_at, s.updated_at
                """, this::mapSession, id).stream().findFirst();
    }

    @Override
    public ConversationSessionRecord touch(UUID id) {
        jdbcTemplate.update(
                "update conversation_session set updated_at = ? where id = ?",
                Timestamp.from(Instant.now()),
                id
        );
        return findById(id).orElseThrow();
    }

    private ConversationSessionRecord mapSession(ResultSet rs, int rowNum) throws SQLException {
        return new ConversationSessionRecord(
                rs.getObject("id", UUID.class),
                ConversationSessionStatus.valueOf(rs.getString("status")),
                rs.getString("title"),
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant(),
                rs.getLong("message_count")
        );
    }
}
