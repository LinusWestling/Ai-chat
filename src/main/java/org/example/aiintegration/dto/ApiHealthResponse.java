package org.example.aiintegration.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Liveness probe for the HTTP API (does not call OpenRouter)")
public record ApiHealthResponse(
        @Schema(example = "UP") String status,
        @Schema(example = "AI-integration") String service,
        @Schema(description = "What this check validates", example = "Spring MVC and this controller are reachable")
        String detail
) {
}
