package com.example.service.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "ollama")
public record OllamaProperties(
        @DefaultValue("http://localhost:11434") String baseUrl,
        @DefaultValue("llama3") String model,
        @DefaultValue("You are an AI assistant helping customer support agents respond to customers. Be concise and friendly.") String systemPrompt
) {
}
