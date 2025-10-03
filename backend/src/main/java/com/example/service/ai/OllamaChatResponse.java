package com.example.service.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OllamaChatResponse(
        @JsonProperty("message") OllamaMessage message,
        @JsonProperty("done") boolean done
) {
}
