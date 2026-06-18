package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.RagOptionsRequest;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.rag.RagChunk;
import com.example.generativechat.rag.RagContext;
import com.example.generativechat.rag.RagQueryOptions;
import com.example.generativechat.rag.RagService;
import com.example.generativechat.session.SessionMessageRepository;
import com.example.generativechat.session.SessionRepository;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultChatServiceTest {

    private final ChatModelGateway chatModelGateway = mock(ChatModelGateway.class);
    private final RagService ragService = mock(RagService.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final SessionMessageRepository sessionMessageRepository = mock(SessionMessageRepository.class);
    private DefaultChatService service;

    @BeforeEach
    void setUp() {
        AiProperties properties = new AiProperties();
        service = new DefaultChatService(chatModelGateway, new ChatMessageMapper(), properties, ragService, sessionRepository, sessionMessageRepository);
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
    }

    @Test
    void shouldInjectRetrievedContextIntoChatMessages() {
        ChatCompletionRequest request = new ChatCompletionRequest(
                List.of(new ChatMessageRequest(ChatMessageRole.USER, "What is RAG?")),
                null,
                new RagOptionsRequest(true, 3),
                null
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
    }
}
