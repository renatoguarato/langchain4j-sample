package com.example.generativechat.mapper;

import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {

    public List<ChatMessage> toLangChainMessages(List<ChatMessageRequest> messages) {
        return messages.stream()
                .map(this::toLangChainMessage)
                .toList();
    }

    private ChatMessage toLangChainMessage(ChatMessageRequest request) {
        if (request.role() == ChatMessageRole.SYSTEM) {
            return SystemMessage.from(request.content());
        }
        if (request.role() == ChatMessageRole.ASSISTANT) {
            return AiMessage.from(request.content());
        }
        return UserMessage.from(request.content());
    }
}

