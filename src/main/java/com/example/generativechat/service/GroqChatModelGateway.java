package com.example.generativechat.service;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.exception.AiIntegrationException;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class GroqChatModelGateway implements ChatModelGateway {

    private final AiProperties aiProperties;

    public GroqChatModelGateway(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    @Override
    public ChatResponse generate(List<ChatMessage> messages, ChatModelSettings settings) {
        if (!StringUtils.hasText(settings.apiKey())) {
            throw new AiIntegrationException("A chave da API do GROQ nao foi configurada.");
        }

        try {
            OpenAiChatModel model = OpenAiChatModel.builder()
                    .baseUrl(settings.baseUrl())
                    .apiKey(settings.apiKey())
                    .modelName(settings.model())
                    .temperature(settings.temperature())
                    .topP(settings.topP())
                    .maxTokens(settings.maxTokens())
                    .maxRetries(settings.maxRetries())
                    .timeout(aiProperties.getTimeout())
                    .logRequests(settings.logRequests())
                    .logResponses(settings.logResponses())
                    .build();

            return model.chat(messages);
        } catch (Exception ex) {
            throw new AiIntegrationException("Falha ao consumir o modelo configurado no provedor de LLM.", ex);
        }
    }

    @Override
    public ChatModelSettings currentSettings() {
        return new ChatModelSettings(
                aiProperties.getProvider(),
                aiProperties.getBaseUrl(),
                aiProperties.getApiKey(),
                aiProperties.getModel(),
                aiProperties.getTemperature(),
                aiProperties.getTopP(),
                aiProperties.getMaxTokens(),
                aiProperties.getMaxRetries(),
                aiProperties.isLogRequests(),
                aiProperties.isLogResponses()
        );
    }
}

