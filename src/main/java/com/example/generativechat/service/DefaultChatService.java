package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;
import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatOptionsRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.dto.RagOptionsRequest;
import com.example.generativechat.dto.RagSourceResponse;
import com.example.generativechat.dto.TokenUsageResponse;
import com.example.generativechat.mapper.ChatMessageMapper;
import com.example.generativechat.rag.RagChunk;
import com.example.generativechat.rag.RagContext;
import com.example.generativechat.rag.RagQueryOptions;
import com.example.generativechat.rag.RagService;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DefaultChatService implements ChatService {

    private final ChatModelGateway chatModelGateway;
    private final ChatMessageMapper chatMessageMapper;
    private final AiProperties aiProperties;
    private final RagService ragService;
    private final ChatSessionService chatSessionService;
    private final ChatMessageService chatMessageService;
    private final ObjectMapper objectMapper;

    public DefaultChatService(
            ChatModelGateway chatModelGateway,
            ChatMessageMapper chatMessageMapper,
            AiProperties aiProperties,
            RagService ragService,
            ChatSessionService chatSessionService,
            ChatMessageService chatMessageService,
            ObjectMapper objectMapper
    ) {
        this.chatModelGateway = chatModelGateway;
        this.chatMessageMapper = chatMessageMapper;
        this.aiProperties = aiProperties;
        this.ragService = ragService;
        this.chatSessionService = chatSessionService;
        this.chatMessageService = chatMessageService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatCompletionResponse generate(ChatCompletionRequest request) {
        // Load message history from session if sessionId provided and messages are empty
        List<ChatMessageRequest> messagesToProcess = request.messages();
        if (request.sessionId() != null && (request.messages() == null || request.messages().isEmpty())) {
            messagesToProcess = loadSessionMessageHistory(request.sessionId());
        } else if (messagesToProcess == null) {
            messagesToProcess = new ArrayList<>();
        }

        ChatModelSettings effectiveSettings = merge(chatModelGateway.currentSettings(), request.options());
        RagContext ragContext = ragService.retrieve(extractLatestUserMessage(messagesToProcess), toRagQueryOptions(request.rag()));
        List<ChatMessage> messages = enrichMessages(messagesToProcess, ragContext);
        ChatResponse response = chatModelGateway.generate(
                messages,
                effectiveSettings
        );

        // Persist messages to session if sessionId provided
        if (request.sessionId() != null) {
            persistMessageToSession(request.sessionId(), ChatMessageRole.USER, extractLatestUserMessage(messagesToProcess));
            persistMessageToSession(request.sessionId(), ChatMessageRole.ASSISTANT, response.aiMessage().text(), response.tokenUsage());
            chatSessionService.updateLastActivity(request.sessionId());
        }

        return new ChatCompletionResponse(
                effectiveSettings.provider(),
                effectiveSettings.model(),
                response.aiMessage().text(),
                response.finishReason() != null ? response.finishReason().name() : null,
                toTokenUsage(response.tokenUsage()),
                Instant.now(),
                ragContext.retrievalUsed() && !ragContext.chunks().isEmpty(),
                toSources(ragContext.chunks())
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

    private List<ChatMessageRequest> loadSessionMessageHistory(UUID sessionId) {
        var messages = chatMessageService.getMessageHistory(sessionId, 50);
        return messages.stream()
                .map(msg -> new ChatMessageRequest(
                        ChatMessageRole.valueOf(msg.role().toUpperCase()),
                        msg.content()
                ))
                .toList();
    }

    private void persistMessageToSession(UUID sessionId, ChatMessageRole role, String content) {
        persistMessageToSession(sessionId, role, content, null);
    }

    private void persistMessageToSession(UUID sessionId, ChatMessageRole role, String content, TokenUsage tokenUsage) {
        var tokenJson = tokenUsage != null ? objectMapper.valueToTree(
                new TokenUsageResponse(
                        tokenUsage.inputTokenCount(),
                        tokenUsage.outputTokenCount(),
                        tokenUsage.totalTokenCount()
                )
        ) : null;
        chatMessageService.saveMessage(sessionId, role.name().toLowerCase(), content, tokenJson);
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

    private List<ChatMessage> enrichMessages(List<ChatMessageRequest> messagesToProcess, RagContext ragContext) {
        List<ChatMessage> messages = new ArrayList<>(chatMessageMapper.toLangChainMessages(messagesToProcess));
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
}
