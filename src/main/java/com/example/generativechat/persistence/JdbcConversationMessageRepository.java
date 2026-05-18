package com.example.generativechat.persistence;

import com.example.generativechat.dto.ChatMessageRole;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcConversationMessageRepository implements ConversationMessageRepository {

    private static final TypeReference<List<SourceSnapshotRecord>> SOURCES_TYPE = new TypeReference<>() {
    };

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcConversationMessageRepository(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public ConversationMessageRecord append(
            UUID sessionId,
            ChatMessageRole role,
            String content,
            ConversationMessageStatus status
    ) {
        int sequenceNumber = nextSequenceNumber(sessionId);
        Instant now = Instant.now();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement("""
                    insert into conversation_message
                        (session_id, sequence_number, role, content, status, created_at)
                    values (?, ?, ?, ?, ?, ?)
                    """, new String[]{"id"});
            statement.setObject(1, sessionId);
            statement.setInt(2, sequenceNumber);
            statement.setString(3, role.name());
            statement.setString(4, content);
            statement.setString(5, status.name());
            statement.setTimestamp(6, Timestamp.from(now));
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return new ConversationMessageRecord(
                key != null ? key.longValue() : null,
                sessionId,
                sequenceNumber,
                role,
                content,
                status,
                null,
                now
        );
    }

    @Override
    public void markStatus(Long messageId, ConversationMessageStatus status, String failureReason) {
        jdbcTemplate.update(
                "update conversation_message set status = ?, failure_reason = ? where id = ?",
                status.name(),
                failureReason,
                messageId
        );
    }

    @Override
    public void saveAssistantMetadata(AssistantResponseMetadataRecord metadata) {
        jdbcTemplate.update("""
                insert into assistant_response_metadata
                    (message_id, provider, model, finish_reason, input_tokens, output_tokens,
                     total_tokens, retrieval_used, sources, created_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb), ?)
                """,
                metadata.messageId(),
                metadata.provider(),
                metadata.model(),
                metadata.finishReason(),
                metadata.inputTokens(),
                metadata.outputTokens(),
                metadata.totalTokens(),
                metadata.retrievalUsed(),
                toJsonb(metadata.sources()),
                Timestamp.from(metadata.createdAt())
        );
    }

    @Override
    public List<ConversationMessageRecord> findBySessionId(UUID sessionId) {
        return jdbcTemplate.query("""
                select id, session_id, sequence_number, role, content, status, failure_reason, created_at
                from conversation_message
                where session_id = ?
                order by sequence_number
                """, this::mapMessage, sessionId);
    }

    @Override
    public List<AssistantResponseMetadataRecord> findMetadataByMessageIds(List<Long> messageIds) {
        if (messageIds.isEmpty()) {
            return List.of();
        }
        String placeholders = String.join(",", messageIds.stream().map(ignored -> "?").toList());
        return jdbcTemplate.query("""
                select message_id, provider, model, finish_reason, input_tokens, output_tokens,
                       total_tokens, retrieval_used, sources, created_at
                from assistant_response_metadata
                where message_id in (%s)
                """.formatted(placeholders), this::mapMetadata, messageIds.toArray());
    }

    private int nextSequenceNumber(UUID sessionId) {
        Integer current = jdbcTemplate.queryForObject(
                "select coalesce(max(sequence_number), 0) from conversation_message where session_id = ?",
                Integer.class,
                sessionId
        );
        return current == null ? 1 : current + 1;
    }

    private ConversationMessageRecord mapMessage(ResultSet rs, int rowNum) throws SQLException {
        return new ConversationMessageRecord(
                rs.getLong("id"),
                rs.getObject("session_id", UUID.class),
                rs.getInt("sequence_number"),
                ChatMessageRole.valueOf(rs.getString("role")),
                rs.getString("content"),
                ConversationMessageStatus.valueOf(rs.getString("status")),
                rs.getString("failure_reason"),
                rs.getTimestamp("created_at").toInstant()
        );
    }

    private AssistantResponseMetadataRecord mapMetadata(ResultSet rs, int rowNum) throws SQLException {
        return new AssistantResponseMetadataRecord(
                rs.getLong("message_id"),
                rs.getString("provider"),
                rs.getString("model"),
                rs.getString("finish_reason"),
                (Integer) rs.getObject("input_tokens"),
                (Integer) rs.getObject("output_tokens"),
                (Integer) rs.getObject("total_tokens"),
                rs.getBoolean("retrieval_used"),
                fromJson(rs.getString("sources")),
                rs.getTimestamp("created_at").toInstant()
        );
    }

    private String toJsonb(List<SourceSnapshotRecord> sources) {
        try {
            return objectMapper.writeValueAsString(sources == null ? List.of() : sources);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to serialize assistant sources", ex);
        }
    }

    private List<SourceSnapshotRecord> fromJson(String value) {
        try {
            return objectMapper.readValue(value, SOURCES_TYPE);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to deserialize assistant sources", ex);
        }
    }
}
