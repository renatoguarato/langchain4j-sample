package com.example.generativechat.service;

import com.example.generativechat.dto.ChatMessageRequest;
import com.example.generativechat.dto.ChatMessageRole;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationMessageStatus;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ConversationContextService {

    private static final int MAX_CONTEXT_MESSAGES = 20;

    public List<ChatMessageRequest> buildContext(
            List<ConversationMessageRecord> history,
            List<ChatMessageRequest> currentMessages
    ) {
        List<ChatMessageRequest> eligibleHistory = history.stream()
                .filter(message -> message.status() == ConversationMessageStatus.COMPLETED)
                .filter(message -> message.role() == ChatMessageRole.USER || message.role() == ChatMessageRole.ASSISTANT)
                .map(message -> new ChatMessageRequest(message.role(), message.content()))
                .toList();
        int fromIndex = Math.max(0, eligibleHistory.size() - MAX_CONTEXT_MESSAGES);

        List<ChatMessageRequest> context = new ArrayList<>(eligibleHistory.subList(fromIndex, eligibleHistory.size()));
        context.addAll(currentMessages);
        return context;
    }
}
