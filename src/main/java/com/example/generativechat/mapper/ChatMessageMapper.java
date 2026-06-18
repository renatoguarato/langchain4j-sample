package com.example.generativechat.mapper;

import com.example.generativechat.dto.*;
import com.example.generativechat.entity.ChatMessage;
import com.example.generativechat.entity.ChatSession;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {

    // LangChain4j message conversions
    public List<dev.langchain4j.data.message.ChatMessage> toLangChainMessages(List<ChatMessageRequest> messages) {
        return messages.stream()
                .map(this::toLangChainMessage)
                .toList();
    }

    private dev.langchain4j.data.message.ChatMessage toLangChainMessage(ChatMessageRequest request) {
        if (request.role() == ChatMessageRole.SYSTEM) {
            return SystemMessage.from(request.content());
        }
        if (request.role() == ChatMessageRole.ASSISTANT) {
            return AiMessage.from(request.content());
        }
        return UserMessage.from(request.content());
    }

    // ChatSession entity to DTO conversions
    public ChatSessionResponse toSessionResponse(ChatSession entity) {
        return new ChatSessionResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getLastActivityAt()
        );
    }

    // ChatMessage entity to DTO conversions
    public ChatMessageResponse toMessageResponse(ChatMessage entity) {
        return new ChatMessageResponse(
                entity.getId(),
                entity.getRole(),
                entity.getContent(),
                entity.getCreatedAt(),
                entity.getTokenUsageJson()
        );
    }

    public ChatMessageHistoryResponse toMessageHistoryResponse(List<ChatMessage> messages) {
        return new ChatMessageHistoryResponse(
                messages.stream()
                        .map(this::toMessageResponse)
                        .toList()
        );
    }
}


