package com.example.service.chat.service;

import com.example.service.ai.OllamaClient;
import com.example.service.ai.OllamaException;
import com.example.service.ai.OllamaMessage;
import com.example.service.chat.dto.ConversationSummary;
import com.example.service.chat.dto.MessageResponse;
import com.example.service.chat.exception.ConversationNotFoundException;
import com.example.service.chat.model.Conversation;
import com.example.service.chat.model.Message;
import com.example.service.chat.model.MessageSender;
import com.example.service.chat.repository.ConversationRepository;
import com.example.service.chat.repository.MessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final OllamaClient ollamaClient;

    public ChatService(ConversationRepository conversationRepository,
                       MessageRepository messageRepository,
                       OllamaClient ollamaClient) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.ollamaClient = ollamaClient;
    }

    @Transactional(readOnly = true)
    public List<ConversationSummary> listConversations() {
        return conversationRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(conversation -> toSummary(conversation,
                        messageRepository.findFirstByConversationIdOrderByCreatedAtDesc(conversation.getId())))
                .toList();
    }

    public ConversationSummary createConversation(String customerName) {
        Conversation conversation = new Conversation(customerName);
        Conversation saved = conversationRepository.save(conversation);
        return toSummary(saved, Optional.empty());
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> listMessages(UUID conversationId) {
        verifyConversationExists(conversationId);
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(ChatService::toResponse)
                .toList();
    }

    public MessageResponse addMessage(UUID conversationId, MessageSender sender, String content) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));

        Message message = new Message(sender, content);
        conversation.addMessage(message);
        Message persisted = messageRepository.save(message);
        // conversation is managed within the persistence context; touching it updates the timestamp
        conversationRepository.save(conversation);
        return toResponse(persisted);
    }

    public MessageResponse generateAiReply(UUID conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));

        List<Message> history = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        if (history.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot generate AI reply for an empty conversation");
        }

        List<OllamaMessage> promptMessages = new ArrayList<>();
        promptMessages.add(ollamaClient.systemPrompt());
        for (Message message : history) {
            promptMessages.add(new OllamaMessage(mapSenderToRole(message.getSender()), message.getContent()));
        }

        String aiContent;
        try {
            aiContent = ollamaClient.generate(promptMessages);
        } catch (OllamaException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "AI service failed: " + ex.getMessage(), ex);
        }

        String cleanedContent = normalizeAiContent(aiContent);
        if (cleanedContent.isEmpty()) {
            cleanedContent = DEFAULT_EMPTY_AI_FALLBACK;
        }

        Message aiMessage = new Message(MessageSender.AI, cleanedContent);
        conversation.addMessage(aiMessage);
        Message persisted = messageRepository.save(aiMessage);
        conversationRepository.save(conversation);
        return toResponse(persisted);
    }

    private static String mapSenderToRole(MessageSender sender) {
        return switch (sender) {
            case CUSTOMER -> "user";
            case AGENT, AI -> "assistant";
        };
    }

    private void verifyConversationExists(UUID conversationId) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new ConversationNotFoundException(conversationId);
        }
    }

    private static ConversationSummary toSummary(Conversation conversation, Optional<Message> lastMessage) {
        String preview = lastMessage.map(Message::getContent).orElse("New conversation");
        return new ConversationSummary(
                conversation.getId(),
                conversation.getCustomerName(),
                preview,
                conversation.getUpdatedAt()
        );
    }

    private static final Pattern MARKDOWN_EMPHASIS = Pattern.compile("^(?:\\*\\*|__)(.+?)(?:\\*\\*|__)\\s*$", Pattern.DOTALL);
    private static final String DEFAULT_EMPTY_AI_FALLBACK = "I'm still thinking—could you try asking again?";

    private static String normalizeAiContent(String raw) {
        if (raw == null) {
            return "";
        }

        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        Matcher emphasisMatcher = MARKDOWN_EMPHASIS.matcher(trimmed);
        if (emphasisMatcher.matches()) {
            trimmed = emphasisMatcher.group(1).trim();
        }

        // Remove leading markdown bullet markers if message is just an asterisk or bullet without text
        trimmed = trimmed.replaceAll("^\\*+\\s*$", "").trim();

        return trimmed;
    }

    private static MessageResponse toResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getSender(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
