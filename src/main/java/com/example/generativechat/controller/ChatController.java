package com.example.generativechat.controller;

import com.example.generativechat.dto.*;
import com.example.generativechat.service.ChatService;
import com.example.generativechat.service.ChatSessionService;
import com.example.generativechat.service.ChatMessageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;
    private final ChatSessionService chatSessionService;
    private final ChatMessageService chatMessageService;

    public ChatController(
            ChatService chatService,
            ChatSessionService chatSessionService,
            ChatMessageService chatMessageService
    ) {
        this.chatService = chatService;
        this.chatSessionService = chatSessionService;
        this.chatMessageService = chatMessageService;
    }

    @PostMapping("/completions")
    public ResponseEntity<ChatCompletionResponse> chat(@Valid @RequestBody ChatCompletionRequest request) {
        return ResponseEntity.ok(chatService.generate(request));
    }

    @GetMapping("/config")
    public ResponseEntity<ChatConfigurationResponse> config() {
        return ResponseEntity.ok(chatService.getConfiguration());
    }

    // Session Management Endpoints

    @PostMapping("/sessions")
    public ResponseEntity<ChatSessionResponse> createSession(@RequestBody CreateChatSessionRequest request) {
        ChatSessionResponse session = chatSessionService.createSession(request.title(), request.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ChatSessionResponse> getSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(chatSessionService.getSession(sessionId));
    }

    @GetMapping("/sessions")
    public ResponseEntity<ChatSessionListResponse> listSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastActivityAt").descending());
        Page<ChatSessionResponse> sessionPage = chatSessionService.listSessions(pageable);
        
        ChatSessionListResponse response = new ChatSessionListResponse(
                sessionPage.getContent(),
                page,
                size,
                sessionPage.getTotalElements(),
                sessionPage.getTotalPages()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable UUID sessionId) {
        chatSessionService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<ChatMessageHistoryResponse> getSessionMessages(@PathVariable UUID sessionId) {
        var messages = chatMessageService.getAllMessages(sessionId);
        return ResponseEntity.ok(new ChatMessageHistoryResponse(messages));
    }
}

