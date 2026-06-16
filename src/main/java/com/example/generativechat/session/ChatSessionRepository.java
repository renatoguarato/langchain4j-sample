package com.example.generativechat.session;

import com.example.generativechat.dto.SessionMessageResponse;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ChatSessionRepository {

    private final JdbcClient jdbc;

    public ChatSessionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void createSession(UUID id) {
        jdbc.sql("insert into chat_session(id) values (:id)")
                .param("id", id)
                .update();
    }

    public boolean existsById(UUID id) {
        return Boolean.TRUE.equals(
                jdbc.sql("select exists(select 1 from chat_session where id = :id)")
                        .param("id", id)
                        .query(Boolean.class)
                        .single()
        );
    }

    @Transactional
    public void deleteById(UUID id) {
        jdbc.sql("delete from chat_session where id = :id")
                .param("id", id)
                .update();
    }

    @Transactional
    public void appendMessages(UUID sessionId, String userContent, String assistantContent) {
        int nextPosition = jdbc.sql(
                "select coalesce(max(position) + 1, 0) from chat_message where session_id = :sid")
                .param("sid", sessionId)
                .query(Integer.class)
                .single();

        jdbc.sql("insert into chat_message(session_id, role, content, position) values (:sid, 'USER', :content, :pos)")
                .param("sid", sessionId)
                .param("content", userContent)
                .param("pos", nextPosition)
                .update();

        jdbc.sql("insert into chat_message(session_id, role, content, position) values (:sid, 'ASSISTANT', :content, :pos)")
                .param("sid", sessionId)
                .param("content", assistantContent)
                .param("pos", nextPosition + 1)
                .update();
    }

    public List<SessionMessageResponse> findMessagesBySessionId(UUID sessionId) {
        return jdbc.sql(
                "select role, content, created_at from chat_message where session_id = :sid order by position")
                .param("sid", sessionId)
                .query((rs, _) -> new SessionMessageResponse(
                        rs.getString("role"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at").toInstant()
                ))
                .list();
    }

    public Instant getCreatedAt(UUID sessionId) {
        return jdbc.sql("select created_at from chat_session where id = :id")
                .param("id", sessionId)
                .query((rs, _) -> rs.getTimestamp("created_at").toInstant())
                .single();
    }
}
