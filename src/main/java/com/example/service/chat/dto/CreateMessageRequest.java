package com.example.service.chat.dto;

import com.example.service.chat.model.MessageSender;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMessageRequest(
        @NotNull(message = "Sender is required")
        MessageSender sender,
        @NotBlank(message = "Message content is required")
        String content
) {
}
