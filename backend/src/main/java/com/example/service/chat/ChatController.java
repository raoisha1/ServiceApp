package com.example.service.chat;

import com.example.service.chat.dto.AiAssistRequest;
import com.example.service.chat.dto.ConversationSummary;
import com.example.service.chat.dto.CreateConversationRequest;
import com.example.service.chat.dto.CreateMessageRequest;
import com.example.service.chat.dto.MessageResponse;
import com.example.service.chat.model.MessageSender;
import com.example.service.chat.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/conversations")
    public List<ConversationSummary> listConversations() {
        return chatService.listConversations();
    }

    @PostMapping("/conversations")
    public ResponseEntity<ConversationSummary> createConversation(
            @Valid @RequestBody CreateConversationRequest request
    ) {
        ConversationSummary summary = chatService.createConversation(request.customerName());
        return ResponseEntity.status(HttpStatus.CREATED).body(summary);
    }

    @GetMapping("/conversations/{id}/messages")
    public List<MessageResponse> listMessages(@PathVariable("id") UUID conversationId) {
        return chatService.listMessages(conversationId);
    }

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity<MessageResponse> addMessage(
            @PathVariable("id") UUID conversationId,
            @Valid @RequestBody CreateMessageRequest request
    ) {
        MessageResponse response = chatService.addMessage(conversationId, request.sender(), request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/conversations/{id}/assist")
    public ResponseEntity<MessageResponse> requestAiSupport(
            @PathVariable("id") UUID conversationId,
            @RequestBody(required = false) AiAssistRequest request
    ) {
        if (request != null && request.message() != null && !request.message().isBlank()) {
            chatService.addMessage(conversationId, MessageSender.CUSTOMER, request.message());
        }
        MessageResponse response = chatService.generateAiReply(conversationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
