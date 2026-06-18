package com.example.generativechat.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;
import java.util.UUID;
import com.fasterxml.jackson.databind.JsonNode;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession session;

    @Column(nullable = false, length = 50)
    private String role;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode tokenUsageJson;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    public ChatMessage() {
        this.id = UUID.randomUUID();
        this.createdAt = OffsetDateTime.now();
    }

    public ChatMessage(ChatSession session, String role, String content) {
        this();
        this.session = session;
        this.role = role;
        this.content = content;
    }

    public ChatMessage(ChatSession session, String role, String content, JsonNode tokenUsageJson) {
        this(session, role, content);
        this.tokenUsageJson = tokenUsageJson;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ChatSession getSession() {
        return session;
    }

    public void setSession(ChatSession session) {
        this.session = session;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public JsonNode getTokenUsageJson() {
        return tokenUsageJson;
    }

    public void setTokenUsageJson(JsonNode tokenUsageJson) {
        this.tokenUsageJson = tokenUsageJson;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
