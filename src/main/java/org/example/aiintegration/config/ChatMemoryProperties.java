package org.example.aiintegration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chat.memory")
public record ChatMemoryProperties(int maxMessages) {
}
