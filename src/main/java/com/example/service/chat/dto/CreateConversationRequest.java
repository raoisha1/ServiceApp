package com.example.service.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateConversationRequest(
        @NotBlank(message = "Customer name is required")
        String customerName
) {
}
