package com.example.generativechat.service;

import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationMessageStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationContextServiceTest {

    private final ConversationContextService service = new ConversationContextService();

    @Test
    void shouldUseRecentCompletedHistoryAndCurrentMessages() {
        UUID sessionId = UUID.randomUUID();
        List<ConversationMessageRecord> history = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            history.add(new ConversationMessageRecord(
                    (long) i,
                    sessionId,
                    i,
                    ChatMessageRole.USER,
                    "message " + i,
                    ConversationMessageStatus.COMPLETED,
                    null,
                    Instant.now()
            ));
        }

        List<ChatMessageRequest> context = service.buildContext(
                history,
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "current"))
        );

        assertThat(context).hasSize(21);
        assertThat(context.getFirst().content()).isEqualTo("message 6");
        assertThat(context.getLast().content()).isEqualTo("current");
    }

    @Test
    void shouldIgnoreFailedMessages() {
        UUID sessionId = UUID.randomUUID();

        List<ChatMessageRequest> context = service.buildContext(
                List.of(new ConversationMessageRecord(
                        1L,
                        sessionId,
                        1,
                        ChatMessageRole.USER,
                        "failed",
                        ConversationMessageStatus.FAILED,
                        "provider unavailable",
                        Instant.now()
                )),
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "current"))
        );

        assertThat(context).extracting(ChatMessageRequest::content).containsExactly("current");
    }
}
