package org.example.aiintegration.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI aiIntegrationOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("AI Integration Middleware")
                .version("v1")
                .description("Middleware service that routes chat requests to an LLM with " +
                        "configurable personalities, per-session memory, and retry on failures."));
    }
}
