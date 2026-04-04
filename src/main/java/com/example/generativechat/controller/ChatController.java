package com.example.generativechat.controller;

import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;
import com.example.generativechat.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/completions")
    public ResponseEntity<ChatCompletionResponse> chat(@Valid @RequestBody ChatCompletionRequest request) {
        return ResponseEntity.ok(chatService.generate(request));
    }

    @GetMapping("/config")
    public ResponseEntity<ChatConfigurationResponse> config() {
        return ResponseEntity.ok(chatService.getConfiguration());
    }
}

