package com.example.generativechat.session;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SessionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        jdbcTemplate.update("insert into conversation_session (session_id, created_at, last_used_at) values (?, ?, ?)",
                sessionId, Timestamp.from(now), Timestamp.from(now));
        return sessionId;
    }

    public boolean existsSession(String sessionId) {
        Integer count = jdbcTemplate.queryForObject("select count(1) from conversation_session where session_id = ?", Integer.class, sessionId);
        return count != null && count > 0;
    }

    public void updateLastUsed(String sessionId) {
        jdbcTemplate.update("update conversation_session set last_used_at = ? where session_id = ?", Timestamp.from(Instant.now()), sessionId);
    }

    public void saveMessage(String sessionId, String role, String content) {
        jdbcTemplate.update("insert into chat_message (session_id, role, content, created_at) values (?, ?, ?, ?)",
                sessionId, role, content, Timestamp.from(Instant.now()));
    }
}
