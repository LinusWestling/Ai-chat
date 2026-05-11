package org.example.aiintegration.service;

import org.example.aiintegration.config.ChatMemoryProperties;
import org.example.aiintegration.dto.ChatMessage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationMemoryTest {

    @Test
    void capsHistoryAtMaxMessages() {
        var memory = new ConversationMemory(new ChatMemoryProperties(6));

        for (int i = 0; i < 10; i++) {
            memory.append("s1", ChatMessage.user("msg-" + i));
        }

        var history = memory.history("s1");
        assertThat(history).hasSize(6);
        assertThat(history.getFirst().content()).isEqualTo("msg-4");
        assertThat(history.getLast().content()).isEqualTo("msg-9");
    }

    @Test
    void separatesSessions() {
        var memory = new ConversationMemory(new ChatMemoryProperties(6));
        memory.append("a", ChatMessage.user("a-msg"));
        memory.append("b", ChatMessage.user("b-msg"));

        assertThat(memory.history("a")).extracting(ChatMessage::content).containsExactly("a-msg");
        assertThat(memory.history("b")).extracting(ChatMessage::content).containsExactly("b-msg");
    }

    @Test
    void nullSessionReturnsEmpty() {
        var memory = new ConversationMemory(new ChatMemoryProperties(6));
        memory.append(null, ChatMessage.user("x"));
        assertThat(memory.history(null)).isEmpty();
    }
}
