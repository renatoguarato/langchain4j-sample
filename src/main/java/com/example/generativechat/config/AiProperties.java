package com.example.generativechat.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    @NotBlank
    private String provider = "groq";

    @NotBlank
    private String baseUrl = "https://api.groq.com/openai/v1";

    private String apiKey;

    @NotBlank
    private String model = "llama-3.1-8b-instant";

    @DecimalMin("0.0")
    @DecimalMax("2.0")
    private Double temperature = 0.7;

    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double topP = 1.0;

    @Min(1)
    private Integer maxTokens = 1024;

    @Min(0)
    private Integer maxRetries = 2;

    private Duration timeout = Duration.ofSeconds(60);

    private boolean logRequests;

    private boolean logResponses;

    @Valid
    private final Embedding embedding = new Embedding();

    @Valid
    private final Rag rag = new Rag();

    @Valid
    private final Cors cors = new Cors();

    @Valid
    private final ChatSession chatSession = new ChatSession();

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getTopP() {
        return topP;
    }

    public void setTopP(Double topP) {
        this.topP = topP;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public boolean isLogRequests() {
        return logRequests;
    }

    public void setLogRequests(boolean logRequests) {
        this.logRequests = logRequests;
    }

    public boolean isLogResponses() {
        return logResponses;
    }

    public void setLogResponses(boolean logResponses) {
        this.logResponses = logResponses;
    }

    public Embedding getEmbedding() {
        return embedding;
    }

    public Rag getRag() {
        return rag;
    }

    public Cors getCors() {
        return cors;
    }

    public ChatSession getChatSession() {
        return chatSession;
    }

    public static class Embedding {

        @NotBlank
        private String baseUrl = "http://localhost:11434";

        @NotBlank
        private String model = "nomic-embed-text";

        @Min(1)
        private Integer dimensions = 768;

        private Duration timeout = Duration.ofSeconds(60);

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public Integer getDimensions() {
            return dimensions;
        }

        public void setDimensions(Integer dimensions) {
            this.dimensions = dimensions;
        }

        public Duration getTimeout() {
            return timeout;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }
    }

    public static class Rag {

        private boolean enabled = true;

        private boolean defaultUseRetrieval = true;

        @Min(1)
        private Integer topK = 4;

        @DecimalMin("0.0")
        @DecimalMax("1.0")
        private Double minScore = 0.15;

        @Min(1)
        private Integer maxContentPreviewLength = 220;

        @NotBlank
        private String promptInstruction = "Use the retrieved context when it is relevant. If the context is insufficient, say so clearly and answer only from what is supported by the context or the user message.";

        @Valid
        private final Chunking chunking = new Chunking();

        @Valid
        private final Ingestion ingestion = new Ingestion();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isDefaultUseRetrieval() {
            return defaultUseRetrieval;
        }

        public void setDefaultUseRetrieval(boolean defaultUseRetrieval) {
            this.defaultUseRetrieval = defaultUseRetrieval;
        }

        public Integer getTopK() {
            return topK;
        }

        public void setTopK(Integer topK) {
            this.topK = topK;
        }

        public Double getMinScore() {
            return minScore;
        }

        public void setMinScore(Double minScore) {
            this.minScore = minScore;
        }

        public Integer getMaxContentPreviewLength() {
            return maxContentPreviewLength;
        }

        public void setMaxContentPreviewLength(Integer maxContentPreviewLength) {
            this.maxContentPreviewLength = maxContentPreviewLength;
        }

        public String getPromptInstruction() {
            return promptInstruction;
        }

        public void setPromptInstruction(String promptInstruction) {
            this.promptInstruction = promptInstruction;
        }

        public Chunking getChunking() {
            return chunking;
        }

        public Ingestion getIngestion() {
            return ingestion;
        }
    }

    public static class Chunking {

        @Min(100)
        private Integer maxCharacters = 1200;

        @Min(0)
        private Integer overlapCharacters = 200;

        public Integer getMaxCharacters() {
            return maxCharacters;
        }

        public void setMaxCharacters(Integer maxCharacters) {
            this.maxCharacters = maxCharacters;
        }

        public Integer getOverlapCharacters() {
            return overlapCharacters;
        }

        public void setOverlapCharacters(Integer overlapCharacters) {
            this.overlapCharacters = overlapCharacters;
        }
    }

    public static class Ingestion {

        private List<String> supportedContentTypes = new ArrayList<>(List.of(
                "text/plain",
                "text/markdown",
                "application/json",
                "text/csv",
                "application/xml"
        ));

        public List<String> getSupportedContentTypes() {
            return supportedContentTypes;
        }

        public void setSupportedContentTypes(List<String> supportedContentTypes) {
            this.supportedContentTypes = supportedContentTypes;
        }
    }

    public static class Cors {

        private List<String> allowedOrigins = new ArrayList<>(List.of("*"));

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class ChatSession {

        @Min(1)
        private Integer messageHistoryWindowSize = 50;

        @Min(1)
        private Integer maxMessagesPerSession = 10000;

        public Integer getMessageHistoryWindowSize() {
            return messageHistoryWindowSize;
        }

        public void setMessageHistoryWindowSize(Integer messageHistoryWindowSize) {
            this.messageHistoryWindowSize = messageHistoryWindowSize;
        }

        public Integer getMaxMessagesPerSession() {
            return maxMessagesPerSession;
        }

        public void setMaxMessagesPerSession(Integer maxMessagesPerSession) {
            this.maxMessagesPerSession = maxMessagesPerSession;
        }
    }
}
