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
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DefaultChatService implements ChatService {

    private final ChatModelGateway chatModelGateway;
    private final ChatMessageMapper chatMessageMapper;
    private final AiProperties aiProperties;
    private final RagService ragService;

    public DefaultChatService(
            ChatModelGateway chatModelGateway,
            ChatMessageMapper chatMessageMapper,
            AiProperties aiProperties,
            RagService ragService
    ) {
        this.chatModelGateway = chatModelGateway;
        this.chatMessageMapper = chatMessageMapper;
        this.aiProperties = aiProperties;
        this.ragService = ragService;
    }

    @Override
    public ChatCompletionResponse generate(ChatCompletionRequest request) {
        ChatModelSettings effectiveSettings = merge(chatModelGateway.currentSettings(), request.options());
        RagContext ragContext = ragService.retrieve(extractLatestUserMessage(request.messages()), toRagQueryOptions(request.rag()));
        List<ChatMessage> messages = enrichMessages(request, ragContext);
        ChatResponse response = chatModelGateway.generate(
                messages,
                effectiveSettings
        );

        return new ChatCompletionResponse(
                effectiveSettings.provider(),
                effectiveSettings.model(),
                response.aiMessage().text(),
                response.finishReason() != null ? response.finishReason().name() : null,
                toTokenUsage(response.tokenUsage()),
                Instant.now(),
                ragContext.retrievalUsed() && !ragContext.chunks().isEmpty(),
            toSources(ragContext.chunks()),
            null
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
}
