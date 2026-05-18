package com.example.generativechat.controller;

import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;
import com.example.generativechat.dto.ChatSessionHistoryResponse;
import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.dto.CreateChatSessionRequest;
import com.example.generativechat.service.ChatService;
import com.example.generativechat.service.ConversationSessionService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;
    private final ConversationSessionService conversationSessionService;

    public ChatController(ChatService chatService, ConversationSessionService conversationSessionService) {
        this.chatService = chatService;
        this.conversationSessionService = conversationSessionService;
    }

    @PostMapping("/completions")
    public ResponseEntity<ChatCompletionResponse> chat(@Valid @RequestBody ChatCompletionRequest request) {
        return ResponseEntity.ok(chatService.generate(request));
    }

    @GetMapping("/config")
    public ResponseEntity<ChatConfigurationResponse> config() {
        return ResponseEntity.ok(chatService.getConfiguration());
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSessionResponse> createSession(
            @Valid @RequestBody(required = false) CreateChatSessionRequest request
    ) {
        String title = request != null ? request.title() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(conversationSessionService.create(title));
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ChatSessionResponse> getSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(conversationSessionService.get(sessionId));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<ChatSessionHistoryResponse> getSessionMessages(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(conversationSessionService.history(sessionId));
    }
}
