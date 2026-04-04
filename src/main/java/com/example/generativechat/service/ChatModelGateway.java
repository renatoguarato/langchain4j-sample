package com.example.generativechat.service;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import java.util.List;

public interface ChatModelGateway {

    ChatResponse generate(List<ChatMessage> messages, ChatModelSettings settings);

    ChatModelSettings currentSettings();
}

