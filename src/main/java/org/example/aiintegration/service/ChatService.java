package org.example.aiintegration.service;

import org.example.aiintegration.client.LlmClient;
import org.example.aiintegration.config.PersonalityProperties;
import org.example.aiintegration.dto.ChatMessage;
import org.example.aiintegration.dto.ChatRequest;
import org.example.aiintegration.dto.ChatResponse;
import org.example.aiintegration.exception.UnknownPersonalityException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final LlmClient llmClient;
    private final ConversationMemory memory;
    private final PersonalityProperties personalities;

    public ChatService(LlmClient llmClient,
                       ConversationMemory memory,
                       PersonalityProperties personalities) {
        this.llmClient = llmClient;
        this.memory = memory;
        this.personalities = personalities;
    }

    public ChatResponse chat(ChatRequest request) {
        String systemPrompt = personalities.promptFor(request.personality());
        if (systemPrompt == null) {
            throw new UnknownPersonalityException(request.personality());
        }

        List<ChatMessage> history = memory.history(request.sessionId());
        ChatMessage userMessage = ChatMessage.user(request.message());

        List<ChatMessage> outgoing = new ArrayList<>(history.size() + 2);
        outgoing.add(ChatMessage.system(systemPrompt));
        outgoing.addAll(history);
        outgoing.add(userMessage);

        String reply = llmClient.complete(outgoing);

        memory.append(request.sessionId(), userMessage);
        memory.append(request.sessionId(), ChatMessage.assistant(reply));

        return new ChatResponse(reply, request.sessionId(), request.personality());
    }
}
