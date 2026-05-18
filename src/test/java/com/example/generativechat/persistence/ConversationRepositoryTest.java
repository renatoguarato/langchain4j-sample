package com.example.generativechat.persistence;

import com.example.generativechat.dto.ChatMessageRole;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationRepositoryTest {

    @Test
    void shouldRepresentChronologicalMessageOrderBySessionSequence() {
        UUID sessionId = UUID.randomUUID();
        List<ConversationMessageRecord> messages = List.of(
                message(sessionId, 2, ChatMessageRole.ASSISTANT, "Ola Ana"),
                message(sessionId, 1, ChatMessageRole.USER, "Meu nome e Ana")
        );

        List<ConversationMessageRecord> ordered = messages.stream()
                .sorted(Comparator.comparingInt(ConversationMessageRecord::sequenceNumber))
                .toList();

        assertThat(ordered).extracting(ConversationMessageRecord::content)
                .containsExactly("Meu nome e Ana", "Ola Ana");
    }

    private ConversationMessageRecord message(UUID sessionId, int sequenceNumber, ChatMessageRole role, String content) {
        return new ConversationMessageRecord(
                (long) sequenceNumber,
                sessionId,
                sequenceNumber,
                role,
                content,
                ConversationMessageStatus.COMPLETED,
                null,
                Instant.parse("2026-04-04T12:00:00Z")
        );
    }
}
