package org.example.aiintegration.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.example.aiintegration.dto.ChatMessage;
import org.example.aiintegration.exception.LlmRateLimitException;
import org.example.aiintegration.exception.LlmServiceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "openrouter.api-key=test-key",
        "openrouter.model=test-model",
        "openrouter.timeout-ms=2000"
})
class OpenRouterClientRetryTest {

    static WireMockServer wireMockServer;

    @Autowired
    OpenRouterClient client;

    @DynamicPropertySource
    static void registerWireMock(DynamicPropertyRegistry registry) {
        wireMockServer = new WireMockServer(wireMockConfig().dynamicPort());
        wireMockServer.start();
        registry.add("openrouter.base-url", () -> "http://localhost:" + wireMockServer.port());
    }

    @BeforeEach
    void resetWireMock() {
        wireMockServer.resetAll();
    }

    @AfterEach
    void stopIfNeeded() {
        // server stays up across tests in this class; explicit stop happens at JVM exit
    }

    @Test
    void retriesOn503ThenSucceeds() {
        wireMockServer.stubFor(post(urlEqualTo("/chat/completions"))
                .inScenario("retry")
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second"));

        wireMockServer.stubFor(post(urlEqualTo("/chat/completions"))
                .inScenario("retry")
                .whenScenarioStateIs("second")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "id":"x",
                                  "model":"test-model",
                                  "choices":[{"index":0,"message":{"role":"assistant","content":"hello"},"finishReason":"stop"}]
                                }
                                """)));

        String reply = client.complete(List.of(ChatMessage.user("hi")));

        assertThat(reply).isEqualTo("hello");
        wireMockServer.verify(2, postRequestedFor(urlEqualTo("/chat/completions")));
    }

    @Test
    void doesNotRetryOn429() {
        wireMockServer.stubFor(post(urlEqualTo("/chat/completions"))
                .willReturn(aResponse().withStatus(429)));

        assertThatThrownBy(() -> client.complete(List.of(ChatMessage.user("hi"))))
                .isInstanceOf(LlmRateLimitException.class);

        wireMockServer.verify(1, postRequestedFor(urlEqualTo("/chat/completions")));
    }
}
