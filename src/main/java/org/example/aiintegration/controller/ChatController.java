package org.example.aiintegration.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.aiintegration.dto.ApiHealthResponse;
import org.example.aiintegration.dto.ChatRequest;
import org.example.aiintegration.dto.ChatResponse;
import org.example.aiintegration.service.ChatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Chat", description = "Chat with an LLM through the middleware")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/health")
    @Operation(summary = "Health check (liveness)", description = "Returns 200 when the app and this API prefix are up. Does not call OpenRouter.")
    public ApiHealthResponse health() {
        return new ApiHealthResponse(
                "UP",
                "AI-integration",
                "Spring MVC and /api/v1 are reachable; this does not verify your OpenRouter key or model.");
    }

    @PostMapping("/chat")
    @Operation(summary = "Send a message to the configured LLM")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.chat(request);
    }
}
