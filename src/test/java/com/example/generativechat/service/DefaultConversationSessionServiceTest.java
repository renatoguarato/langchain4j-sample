package com.example.generativechat.service;

import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.mapper.ConversationSessionMapper;
import com.example.generativechat.persistence.AssistantResponseMetadataRecord;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationMessageRepository;
import com.example.generativechat.persistence.ConversationMessageStatus;
import com.example.generativechat.persistence.ConversationSessionRecord;
import com.example.generativechat.persistence.ConversationSessionRepository;
import com.example.generativechat.persistence.ConversationSessionStatus;
import com.example.generativechat.persistence.SourceSnapshotRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultConversationSessionServiceTest {

    private static final UUID SESSION_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");

    private final ConversationSessionRepository sessionRepository = mock(ConversationSessionRepository.class);
    private final ConversationMessageRepository messageRepository = mock(ConversationMessageRepository.class);
    private final DefaultConversationSessionService service = new DefaultConversationSessionService(
            sessionRepository,
            messageRepository,
            new ConversationSessionMapper()
    );

    @Test
    void shouldCreateEmptySession() {
        when(sessionRepository.create("Support")).thenReturn(session(0));

        var response = service.create(" Support ");

        assertThat(response.sessionId()).isEqualTo(SESSION_ID);
        assertThat(response.messageCount()).isZero();
    }

    @Test
    void shouldReturnEmptySessionHistory() {
        when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(session(0)));
        when(messageRepository.findBySessionId(SESSION_ID)).thenReturn(List.of());

        var response = service.history(SESSION_ID);

        assertThat(response.session().sessionId()).isEqualTo(SESSION_ID);
        assertThat(response.messages()).isEmpty();
    }

    @Test
    void shouldReturnAssistantSourceAttributionInHistory() {
        when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(session(2)));
        when(messageRepository.findBySessionId(SESSION_ID)).thenReturn(List.of(
                message(1L, 1, ChatMessageRole.USER, "What is RAG?"),
                message(2L, 2, ChatMessageRole.ASSISTANT, "Grounded answer")
        ));
        when(messageRepository.findMetadataByMessageIds(List.of(1L, 2L))).thenReturn(List.of(
                new AssistantResponseMetadataRecord(
                        2L,
                        "groq",
                        "llama-3.1-8b-instant",
                        "STOP",
                        null,
                        null,
                        null,
                        true,
                        List.of(new SourceSnapshotRecord(10L, "rag.md", 0, 0.91, "RAG combines...")),
                        Instant.now()
                )
        ));

        var response = service.history(SESSION_ID);

        assertThat(response.messages()).hasSize(2);
        assertThat(response.messages().get(1).retrievalUsed()).isTrue();
        assertThat(response.messages().get(1).sources()).hasSize(1);
    }

    @Test
    void shouldThrowNotFoundForUnknownSession() {
        when(sessionRepository.findById(SESSION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(SESSION_ID)).isInstanceOf(ResourceNotFoundException.class);
    }

    private ConversationSessionRecord session(long messageCount) {
        return new ConversationSessionRecord(
                SESSION_ID,
                ConversationSessionStatus.ACTIVE,
                "Support",
                Instant.parse("2026-04-04T12:00:00Z"),
                Instant.parse("2026-04-04T12:00:00Z"),
                messageCount
        );
    }

    private ConversationMessageRecord message(Long id, int sequenceNumber, ChatMessageRole role, String content) {
        return new ConversationMessageRecord(
                id,
                SESSION_ID,
                sequenceNumber,
                role,
                content,
                ConversationMessageStatus.COMPLETED,
                null,
                Instant.parse("2026-04-04T12:00:00Z")
        );
    }
}
