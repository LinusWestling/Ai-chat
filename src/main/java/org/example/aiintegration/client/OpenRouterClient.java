package org.example.aiintegration.client;

import org.example.aiintegration.config.OpenRouterProperties;
import org.example.aiintegration.dto.ChatMessage;
import org.example.aiintegration.dto.openrouter.OpenRouterRequest;
import org.example.aiintegration.dto.openrouter.OpenRouterResponse;
import org.example.aiintegration.exception.LlmRateLimitException;
import org.example.aiintegration.exception.LlmServiceException;
import org.example.aiintegration.exception.LlmTimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;
import java.util.List;

@Component
public class OpenRouterClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouterClient.class);

    private static final int MAX_ATTEMPTS = 3;
    private static final long INITIAL_BACKOFF_MS = 1000L;
    private static final long MAX_BACKOFF_MS = 4000L;

    private final RestClient restClient;
    private final OpenRouterProperties props;

    public OpenRouterClient(RestClient openRouterRestClient, OpenRouterProperties props) {
        this.restClient = openRouterRestClient;
        this.props = props;
    }

    @Override
    public String complete(List<ChatMessage> messages) {
        LlmServiceException lastRetryable = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return postChatCompletion(messages);
            } catch (LlmRateLimitException | LlmTimeoutException e) {
                throw e;
            } catch (LlmServiceException e) {
                lastRetryable = e;
                if (attempt == MAX_ATTEMPTS) {
                    log.error("Retries exhausted calling OpenRouter: {}", e.getMessage());
                    throw e;
                }
                long sleepMs = Math.min(INITIAL_BACKOFF_MS * (1L << (attempt - 1)), MAX_BACKOFF_MS);
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
        throw lastRetryable != null ? lastRetryable : new LlmServiceException("OpenRouter call failed");
    }

    private String postChatCompletion(List<ChatMessage> messages) {
        log.debug("Calling OpenRouter with {} messages", messages.size());
        try {
            OpenRouterResponse response = restClient.post()
                    .uri("/chat/completions")
                    .body(new OpenRouterRequest(props.model(), messages))
                    .retrieve()
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new LlmServiceException("OpenRouter server error: " + res.getStatusCode());
                    })
                    .onStatus(status -> status.value() == 429, (req, res) -> {
                        throw new LlmRateLimitException(
                                "OpenRouter returned HTTP 429 (rate limit or insufficient credits). "
                                        + "Wait before retrying; repeated calls count against your limit.");
                    })
                    .body(OpenRouterResponse.class);

            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new LlmServiceException("Empty response from OpenRouter");
            }
            return response.choices().getFirst().message().content();

        } catch (HttpServerErrorException | ResourceAccessException e) {
            if (e instanceof ResourceAccessException && isLikelyReadTimeout(e)) {
                throw new LlmTimeoutException(
                        "OpenRouter did not respond within openrouter.timeout-ms. "
                                + "Free-tier and busy models often need a longer timeout.",
                        e);
            }
            throw new LlmServiceException("OpenRouter unavailable: " + e.getMessage(), e);
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new LlmRateLimitException(
                    "OpenRouter returned HTTP 429 (rate limit or insufficient credits). "
                            + "Wait before retrying; repeated calls count against your limit.",
                    e);
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("OpenRouter client error: " + e.getStatusCode() + " " + e.getResponseBodyAsString(), e);
        }
    }

    private static boolean isLikelyReadTimeout(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SocketTimeoutException) {
                return true;
            }
        }
        String msg = e.getMessage();
        if (msg == null) {
            return false;
        }
        String m = msg.toLowerCase();
        return m.contains("read timed out") || m.contains("request timed out");
    }
}
