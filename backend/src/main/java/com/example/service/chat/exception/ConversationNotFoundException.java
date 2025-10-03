package com.example.service.chat.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

public class ConversationNotFoundException extends ResponseStatusException {

    public ConversationNotFoundException(UUID conversationId) {
        super(HttpStatus.NOT_FOUND, "Conversation %s was not found".formatted(conversationId));
    }
}
