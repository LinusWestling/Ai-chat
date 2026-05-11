package org.example.aiintegration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.aiintegration.dto.ChatRequest;
import org.example.aiintegration.dto.ChatResponse;
import org.example.aiintegration.exception.GlobalExceptionHandler;
import org.example.aiintegration.exception.LlmServiceException;
import org.example.aiintegration.exception.UnknownPersonalityException;
import org.example.aiintegration.service.ChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatControllerTest {

    MockMvc mockMvc;
    ChatService chatService;
    ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        chatService = mock(ChatService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ChatController(chatService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void healthReturns200() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("AI-integration"));
    }

    @Test
    void returnsReplyForValidRequest() throws Exception {
        when(chatService.chat(any())).thenReturn(
                new ChatResponse("Start with 2–3 full-body sessions per week ...", "s1", "coach")
        );

        var request = new ChatRequest("coach", "I'm new to the gym—how should I start?", "s1");

        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Start with 2–3 full-body sessions per week ..."))
                .andExpect(jsonPath("$.sessionId").value("s1"))
                .andExpect(jsonPath("$.personality").value("coach"));
    }

    @Test
    void returns400WhenPersonalityMissing() throws Exception {
        String body = """
                {"message":"hi","sessionId":"s1"}
                """;

        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void returns400ForUnknownPersonality() throws Exception {
        when(chatService.chat(any())).thenThrow(new UnknownPersonalityException("ninja"));

        var request = new ChatRequest("ninja", "hi", "s1");

        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns503WhenUpstreamFails() throws Exception {
        when(chatService.chat(any())).thenThrow(new LlmServiceException("upstream down"));

        var request = new ChatRequest("helper", "hi", "s1");

        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }
}
