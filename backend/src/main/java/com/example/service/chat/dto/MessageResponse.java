package com.example.service.chat.dto;

import com.example.service.chat.model.MessageSender;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        MessageSender sender,
        String content,
        Instant createdAt
) {
}
