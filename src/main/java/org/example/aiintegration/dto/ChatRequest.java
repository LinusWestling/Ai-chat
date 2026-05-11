package org.example.aiintegration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "User chat request")
public record ChatRequest(
        @Schema(example = "coach", description = "Personality key configured under personalities.prompts")
        @NotBlank String personality,

        @Schema(example = "What programe is best for beginners?")
        @NotBlank String message,

        @Schema(example = "user-123-abc", description = "Optional session id used to keep conversation history")
        String sessionId
) {
}
