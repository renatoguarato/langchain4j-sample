package com.example.generativechat.service;

import com.example.generativechat.dto.ChatCompletionRequest;
import com.example.generativechat.dto.ChatCompletionResponse;
import com.example.generativechat.dto.ChatConfigurationResponse;

public interface ChatService {

    ChatCompletionResponse generate(ChatCompletionRequest request);

    ChatConfigurationResponse getConfiguration();
}

