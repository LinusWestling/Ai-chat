package org.example.aiintegration.dto.openrouter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.example.aiintegration.dto.ChatMessage;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenRouterResponse(String id, String model, List<Choice> choices) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Choice(int index, ChatMessage message, String finishReason) {
    }
}
