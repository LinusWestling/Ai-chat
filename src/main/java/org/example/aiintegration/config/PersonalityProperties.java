package org.example.aiintegration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "personalities")
public record PersonalityProperties(Map<String, String> prompts) {

    public String promptFor(String personality) {
        if (personality == null || prompts == null) {
            return null;
        }
        return prompts.get(personality.toLowerCase());
    }
}
