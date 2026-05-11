package org.example.aiintegration.client;

import org.example.aiintegration.dto.ChatMessage;

import java.util.List;

public interface LlmClient {

    String complete(List<ChatMessage> messages);
}
