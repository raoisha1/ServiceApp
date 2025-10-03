package com.example.service.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record ConversationSummary(
        UUID id,
        String customerName,
        String lastMessage,
        Instant updatedAt
) {
}
