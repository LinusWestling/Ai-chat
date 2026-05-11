package org.example.aiintegration.dto.openrouter;

import org.example.aiintegration.dto.ChatMessage;

import java.util.List;

public record OpenRouterRequest(String model, List<ChatMessage> messages) {
}
