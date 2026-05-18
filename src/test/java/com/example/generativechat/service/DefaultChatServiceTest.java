package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.RagOptionsRequest;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.mapper.ConversationSessionMapper;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationMessageRepository;
import com.example.generativechat.persistence.ConversationMessageStatus;
import com.example.generativechat.persistence.ConversationSessionRecord;
import com.example.generativechat.persistence.ConversationSessionRepository;
import com.example.generativechat.persistence.ConversationSessionStatus;
import com.example.generativechat.rag.RagChunk;
import com.example.generativechat.rag.RagContext;
import com.example.generativechat.rag.RagQueryOptions;
import com.example.generativechat.rag.RagService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultChatServiceTest {

    private static final UUID SESSION_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");

    private final ChatModelGateway chatModelGateway = mock(ChatModelGateway.class);
    private final RagService ragService = mock(RagService.class);
    private final ConversationSessionRepository sessionRepository = mock(ConversationSessionRepository.class);
    private final ConversationMessageRepository messageRepository = mock(ConversationMessageRepository.class);
    private final ConversationSessionService conversationSessionService = mock(ConversationSessionService.class);
    private DefaultChatService service;

    @BeforeEach
    void setUp() {
        AiProperties properties = new AiProperties();
        service = new DefaultChatService(
                chatModelGateway,
                new ChatMessageMapper(),
                properties,
                ragService,
                sessionRepository,
                messageRepository,
                conversationSessionService,
                new ConversationContextService(),
                new ConversationSessionMapper()
        );
        when(chatModelGateway.currentSettings()).thenReturn(new ChatModelSettings(
                "groq",
                "https://api.groq.com/openai/v1",
                "test-key",
                "llama-3.1-8b-instant",
                0.7,
                1.0,
                1024,
                2,
                false,
                false
        ));
        when(conversationSessionService.requireSession(SESSION_ID)).thenReturn(session(0));
        when(sessionRepository.create(null)).thenReturn(session(0));
        when(sessionRepository.touch(SESSION_ID)).thenReturn(session(2));
        when(messageRepository.append(eq(SESSION_ID), eq(ChatMessageRole.USER), any(), any()))
                .thenReturn(message(1L, 1, ChatMessageRole.USER, "What is RAG?", ConversationMessageStatus.ACCEPTED));
        when(messageRepository.append(eq(SESSION_ID), eq(ChatMessageRole.ASSISTANT), any(), any()))
                .thenReturn(message(2L, 2, ChatMessageRole.ASSISTANT, "Grounded answer", ConversationMessageStatus.COMPLETED));
        when(ragService.retrieve(any(), any())).thenReturn(new RagContext(false, List.of()));
    }

    @Test
    void shouldInjectRetrievedContextIntoChatMessages() {
        ChatCompletionRequest request = new ChatCompletionRequest(
                SESSION_ID,
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "What is RAG?")),
                null,
                new RagOptionsRequest(true, 3)
        );

        when(ragService.retrieve("What is RAG?", new RagQueryOptions(true, 3))).thenReturn(new RagContext(true, List.of(
                new RagChunk(1L, "rag.txt", 0, "RAG combines retrieval with generation.", 0.95)
        )));
        ChatResponse chatResponse = mock(ChatResponse.class);
        when(chatResponse.aiMessage()).thenReturn(AiMessage.from("Grounded answer"));
        when(chatModelGateway.generate(any(), any())).thenReturn(chatResponse);

        var response = service.generate(request);

        ArgumentCaptor<List<ChatMessage>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        verify(chatModelGateway).generate(messagesCaptor.capture(), any());

        assertThat(messagesCaptor.getValue()).hasSize(2);
        assertThat(messagesCaptor.getValue().getFirst()).isInstanceOf(SystemMessage.class);
        assertThat(response.retrievalUsed()).isTrue();
        assertThat(response.sources()).hasSize(1);
        assertThat(response.session().sessionId()).isEqualTo(SESSION_ID);
    }

    @Test
    void shouldContinueWithPriorSessionContext() {
        when(messageRepository.findBySessionId(SESSION_ID)).thenReturn(List.of(
                message(10L, 1, ChatMessageRole.USER, "Meu nome e Ana", ConversationMessageStatus.COMPLETED),
                message(11L, 2, ChatMessageRole.ASSISTANT, "Ola Ana", ConversationMessageStatus.COMPLETED)
        ));
        ChatResponse chatResponse = mock(ChatResponse.class);
        when(chatResponse.aiMessage()).thenReturn(AiMessage.from("Seu nome e Ana"));
        when(chatModelGateway.generate(any(), any())).thenReturn(chatResponse);

        service.generate(new ChatCompletionRequest(
                SESSION_ID,
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Qual e meu nome?")),
                null,
                null
        ));

        ArgumentCaptor<List<ChatMessage>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        verify(chatModelGateway).generate(messagesCaptor.capture(), any());
        assertThat(messagesCaptor.getValue()).hasSize(3);
    }

    @Test
    void shouldCreateSessionWhenSessionIdIsAbsent() {
        ChatResponse chatResponse = mock(ChatResponse.class);
        when(chatResponse.aiMessage()).thenReturn(AiMessage.from("Answer"));
        when(chatModelGateway.generate(any(), any())).thenReturn(chatResponse);

        var response = service.generate(new ChatCompletionRequest(
                null,
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Hello")),
                null,
                null
        ));

        assertThat(response.session().sessionId()).isEqualTo(SESSION_ID);
        verify(sessionRepository).create(null);
    }

    @Test
    void shouldMarkAcceptedMessageFailedWhenGenerationFails() {
        when(chatModelGateway.generate(any(), any())).thenThrow(new IllegalStateException("provider unavailable"));

        assertThatThrownBy(() -> service.generate(new ChatCompletionRequest(
                SESSION_ID,
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "Hello")),
                null,
                null
        ))).isInstanceOf(IllegalStateException.class);

        verify(messageRepository).markStatus(1L, ConversationMessageStatus.FAILED, "provider unavailable");
    }

    private ConversationSessionRecord session(long messageCount) {
        return new ConversationSessionRecord(
                SESSION_ID,
                ConversationSessionStatus.ACTIVE,
                null,
                Instant.parse("2026-04-04T12:00:00Z"),
                Instant.parse("2026-04-04T12:00:00Z"),
                messageCount
        );
    }

    private ConversationMessageRecord message(
            Long id,
            int sequenceNumber,
            ChatMessageRole role,
            String content,
            ConversationMessageStatus status
    ) {
        return new ConversationMessageRecord(
                id,
                SESSION_ID,
                sequenceNumber,
                role,
                content,
                status,
                null,
                Instant.parse("2026-04-04T12:00:00Z")
        );
    }
}
