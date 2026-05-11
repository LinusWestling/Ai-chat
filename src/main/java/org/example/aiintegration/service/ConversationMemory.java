package org.example.aiintegration.service;

import org.example.aiintegration.config.ChatMemoryProperties;
import org.example.aiintegration.dto.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationMemory {

    private final Map<String, Deque<ChatMessage>> store = new ConcurrentHashMap<>();
    private final int maxMessages;

    public ConversationMemory(ChatMemoryProperties props) {
        this.maxMessages = props.maxMessages();
    }

    public List<ChatMessage> history(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return List.of();
        }
        Deque<ChatMessage> deque = store.get(sessionId);
        return deque == null ? List.of() : List.copyOf(deque);
    }

    public void append(String sessionId, ChatMessage message) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        Deque<ChatMessage> deque = store.computeIfAbsent(sessionId, k -> new ArrayDeque<>());
        synchronized (deque) {
            deque.addLast(message);
            while (deque.size() > maxMessages) {
                deque.pollFirst();
            }
        }
    }

    public void clear(String sessionId) {
        if (sessionId != null) {
            store.remove(sessionId);
        }
    }
}
