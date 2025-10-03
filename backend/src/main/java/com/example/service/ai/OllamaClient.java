package com.example.service.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.time.Duration;
import java.util.List;

@Component
public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);

    private final WebClient webClient;
    private final OllamaProperties properties;

    public OllamaClient(WebClient.Builder builder, OllamaProperties properties) {
        this.webClient = builder
                .baseUrl(properties.baseUrl())
                .build();
        this.properties = properties;
    }

    public String generate(List<OllamaMessage> messages) {
        OllamaChatRequest request = new OllamaChatRequest(
                properties.model(),
                messages,
                false
        );

        try {
            OllamaChatResponse response = webClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OllamaChatResponse.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            if (response == null || response.message() == null) {
                throw new OllamaException("Ollama response did not include a message");
            }
            return response.message().content();
        } catch (WebClientException ex) {
            log.error("Failed to call Ollama", ex);
            throw new OllamaException("Failed to reach Ollama service: " + ex.getMessage(), ex);
        }
    }

    public OllamaMessage systemPrompt() {
        return new OllamaMessage("system", properties.systemPrompt());
    }
}
