package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatOptionsRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.dto.RagOptionsRequest;
import com.example.generativechat.dto.RagSourceResponse;
import com.example.generativechat.dto.TokenUsageResponse;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.mapper.ConversationSessionMapper;
import com.example.generativechat.persistence.AssistantResponseMetadataRecord;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationMessageRepository;
import com.example.generativechat.persistence.ConversationMessageStatus;
import com.example.generativechat.persistence.ConversationSessionRecord;
import com.example.generativechat.persistence.ConversationSessionRepository;
import com.example.generativechat.rag.RagChunk;
import com.example.generativechat.rag.RagContext;
import com.example.generativechat.rag.RagQueryOptions;
import com.example.generativechat.rag.RagService;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DefaultChatService implements ChatService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultChatService.class);

    private final ChatModelGateway chatModelGateway;
    private final ChatMessageMapper chatMessageMapper;
    private final AiProperties aiProperties;
    private final RagService ragService;
    private final ConversationSessionRepository sessionRepository;
    private final ConversationMessageRepository messageRepository;
    private final ConversationSessionService conversationSessionService;
    private final ConversationContextService conversationContextService;
    private final ConversationSessionMapper conversationSessionMapper;

    public DefaultChatService(
            ChatModelGateway chatModelGateway,
            ChatMessageMapper chatMessageMapper,
            AiProperties aiProperties,
            RagService ragService,
            ConversationSessionRepository sessionRepository,
            ConversationMessageRepository messageRepository,
            ConversationSessionService conversationSessionService,
            ConversationContextService conversationContextService,
            ConversationSessionMapper conversationSessionMapper
    ) {
        this.chatModelGateway = chatModelGateway;
        this.chatMessageMapper = chatMessageMapper;
        this.aiProperties = aiProperties;
        this.ragService = ragService;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.conversationSessionService = conversationSessionService;
        this.conversationContextService = conversationContextService;
        this.conversationSessionMapper = conversationSessionMapper;
    }

    @Override
    public ChatCompletionResponse generate(ChatCompletionRequest request) {
        ConversationSessionRecord session = request.sessionId() == null
                ? sessionRepository.create(null)
                : conversationSessionService.requireSession(request.sessionId());
        List<ConversationMessageRecord> history = messageRepository.findBySessionId(session.id());
        List<ConversationMessageRecord> acceptedMessages = persistCurrentMessages(session, request.messages());
        ChatModelSettings effectiveSettings = merge(chatModelGateway.currentSettings(), request.options());
        RagContext ragContext = ragService.retrieve(extractLatestUserMessage(request.messages()), toRagQueryOptions(request.rag()));
        List<ChatMessageRequest> contextMessages = conversationContextService.buildContext(history, request.messages());
        ChatCompletionRequest contextRequest = new ChatCompletionRequest(
                session.id(),
                contextMessages,
                request.options(),
                request.rag()
        );
        List<ChatMessage> messages = enrichMessages(contextRequest, ragContext);
        ChatResponse response;
        try {
            response = chatModelGateway.generate(messages, effectiveSettings);
        } catch (RuntimeException ex) {
            markFailed(acceptedMessages, ex);
            LOGGER.warn("Chat completion failed for session {}", session.id());
            throw ex;
        }

        List<RagSourceResponse> sources = toSources(ragContext.chunks());
        acceptedMessages.forEach(message -> messageRepository.markStatus(message.id(), ConversationMessageStatus.COMPLETED, null));
        ConversationMessageRecord assistantMessage = messageRepository.append(
                session.id(),
                ChatMessageRole.ASSISTANT,
                response.aiMessage().text(),
                ConversationMessageStatus.COMPLETED
        );
        messageRepository.saveAssistantMetadata(new AssistantResponseMetadataRecord(
                assistantMessage.id(),
                effectiveSettings.provider(),
                effectiveSettings.model(),
                response.finishReason() != null ? response.finishReason().name() : null,
                tokenUsageValue(response.tokenUsage(), TokenUsagePart.INPUT),
                tokenUsageValue(response.tokenUsage(), TokenUsagePart.OUTPUT),
                tokenUsageValue(response.tokenUsage(), TokenUsagePart.TOTAL),
                ragContext.retrievalUsed() && !ragContext.chunks().isEmpty(),
                conversationSessionMapper.toSourceSnapshots(sources),
                Instant.now()
        ));
        ChatSessionResponse sessionResponse = conversationSessionMapper.toSessionResponse(sessionRepository.touch(session.id()));

        return new ChatCompletionResponse(
                effectiveSettings.provider(),
                effectiveSettings.model(),
                response.aiMessage().text(),
                response.finishReason() != null ? response.finishReason().name() : null,
                toTokenUsage(response.tokenUsage()),
                Instant.now(),
                ragContext.retrievalUsed() && !ragContext.chunks().isEmpty(),
                sources,
                sessionResponse
        );
    }

    @Override
    public ChatConfigurationResponse getConfiguration() {
        ChatModelSettings settings = chatModelGateway.currentSettings();
        return new ChatConfigurationResponse(
                settings.provider(),
                settings.baseUrl(),
                settings.model(),
                settings.temperature(),
                settings.topP(),
                settings.maxTokens(),
                aiProperties.getCors().getAllowedOrigins(),
                aiProperties.getRag().isEnabled(),
                aiProperties.getRag().isDefaultUseRetrieval(),
                aiProperties.getRag().getTopK(),
                aiProperties.getEmbedding().getModel()
        );
    }

    private ChatModelSettings merge(ChatModelSettings current, ChatOptionsRequest options) {
        if (options == null) {
            return current;
        }

        return new ChatModelSettings(
                current.provider(),
                current.baseUrl(),
                current.apiKey(),
                StringUtils.hasText(options.model()) ? options.model() : current.model(),
                options.temperature() != null ? options.temperature() : current.temperature(),
                options.topP() != null ? options.topP() : current.topP(),
                options.maxTokens() != null ? options.maxTokens() : current.maxTokens(),
                current.maxRetries(),
                current.logRequests(),
                current.logResponses()
        );
    }

    private TokenUsageResponse toTokenUsage(TokenUsage tokenUsage) {
        if (tokenUsage == null) {
            return null;
        }
        return new TokenUsageResponse(
                tokenUsage.inputTokenCount(),
                tokenUsage.outputTokenCount(),
                tokenUsage.totalTokenCount()
        );
    }

    private Integer tokenUsageValue(TokenUsage tokenUsage, TokenUsagePart part) {
        if (tokenUsage == null) {
            return null;
        }
        return switch (part) {
            case INPUT -> tokenUsage.inputTokenCount();
            case OUTPUT -> tokenUsage.outputTokenCount();
            case TOTAL -> tokenUsage.totalTokenCount();
        };
    }

    private RagQueryOptions toRagQueryOptions(RagOptionsRequest options) {
        boolean enabled = options == null || options.enabled() == null
                ? aiProperties.getRag().isDefaultUseRetrieval()
                : options.enabled();
        int topK = options != null && options.topK() != null
                ? options.topK()
                : aiProperties.getRag().getTopK();
        return new RagQueryOptions(enabled, topK);
    }

    private String extractLatestUserMessage(List<ChatMessageRequest> messages) {
        return messages.stream()
                .filter(message -> message.role() == ChatMessageRole.USER)
                .reduce((first, second) -> second)
                .map(ChatMessageRequest::content)
                .orElse(null);
    }

    private List<ConversationMessageRecord> persistCurrentMessages(
            ConversationSessionRecord session,
            List<ChatMessageRequest> messages
    ) {
        return messages.stream()
                .map(message -> messageRepository.append(
                        session.id(),
                        message.role(),
                        message.content(),
                        ConversationMessageStatus.ACCEPTED
                ))
                .toList();
    }

    private void markFailed(List<ConversationMessageRecord> acceptedMessages, RuntimeException ex) {
        String reason = StringUtils.hasText(ex.getMessage()) ? ex.getMessage() : ex.getClass().getSimpleName();
        String safeReason = reason.length() > 255 ? reason.substring(0, 255) : reason;
        acceptedMessages.forEach(message -> messageRepository.markStatus(
                message.id(),
                ConversationMessageStatus.FAILED,
                safeReason
        ));
    }

    private List<ChatMessage> enrichMessages(ChatCompletionRequest request, RagContext ragContext) {
        List<ChatMessage> messages = new ArrayList<>(chatMessageMapper.toLangChainMessages(request.messages()));
        if (!ragContext.retrievalUsed() || ragContext.chunks().isEmpty()) {
            return messages;
        }

        messages.addFirst(SystemMessage.from(buildRagInstruction(ragContext.chunks())));
        return messages;
    }

    private String buildRagInstruction(List<RagChunk> chunks) {
        StringBuilder builder = new StringBuilder(aiProperties.getRag().getPromptInstruction())
                .append("\n\nRetrieved context:\n");
        for (RagChunk chunk : chunks) {
            builder.append("[Document ")
                    .append(chunk.documentId())
                    .append(" - ")
                    .append(chunk.filename())
                    .append(" - chunk ")
                    .append(chunk.chunkIndex())
                    .append("]\n")
                    .append(chunk.content())
                    .append("\n\n");
        }
        return builder.toString().trim();
    }

    private List<RagSourceResponse> toSources(List<RagChunk> chunks) {
        int previewLength = aiProperties.getRag().getMaxContentPreviewLength();
        return chunks.stream()
                .map(chunk -> new RagSourceResponse(
                        chunk.documentId(),
                        chunk.filename(),
                        chunk.chunkIndex(),
                        chunk.score(),
                        preview(chunk.content(), previewLength)
                ))
                .toList();
    }

    private String preview(String content, int maxLength) {
        if (!StringUtils.hasText(content) || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }

    private enum TokenUsagePart {
        INPUT,
        OUTPUT,
        TOTAL
    }
}
