package com.example.chatapp.controller;

import com.example.chatapp.dto.ChatMessagePayload;
import com.example.chatapp.dto.ChatMessageRequest;
import com.example.chatapp.model.ChatChannel;
import com.example.chatapp.model.ChatMessage;
import com.example.chatapp.repository.ChatMessageRepository;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageRepository chatMessageRepository;

    public ChatController(
        SimpMessagingTemplate messagingTemplate,
        ChatMessageRepository chatMessageRepository
    ) {
        this.messagingTemplate = messagingTemplate;
        this.chatMessageRepository = chatMessageRepository;
    }

    @MessageMapping("/public.send")
    public void sendPublic(@Valid @Payload ChatMessageRequest request, Principal principal) {
        String sender = requirePrincipal(principal);

        ChatMessage message = new ChatMessage();
        message.setChannel(ChatChannel.PUBLIC);
        message.setSender(sender);
        message.setContent(request.getContent());

        ChatMessage saved = chatMessageRepository.save(message);
        ChatMessagePayload payload = ChatMessagePayload.from(saved);
        messagingTemplate.convertAndSend("/topic/public", payload);
    }

    @MessageMapping("/private.send")
    public void sendPrivate(@Valid @Payload ChatMessageRequest request, Principal principal) {
        String sender = requirePrincipal(principal);

        if (request.getRecipient() == null || request.getRecipient().isBlank()) {
            throw new MessageDeliveryException("Recipient is required for private messages");
        }

        ChatMessage message = new ChatMessage();
        message.setChannel(ChatChannel.PRIVATE);
        message.setSender(sender);
        message.setRecipient(request.getRecipient());
        message.setContent(request.getContent());

        ChatMessage saved = chatMessageRepository.save(message);
        ChatMessagePayload payload = ChatMessagePayload.from(saved);

        messagingTemplate.convertAndSendToUser(request.getRecipient(), "/queue/private", payload);
        messagingTemplate.convertAndSendToUser(sender, "/queue/private", payload);
    }

    private String requirePrincipal(Principal principal) {
        if (principal == null || principal.getName() == null) {
            throw new MessageDeliveryException("Unauthorized");
        }
        return principal.getName();
    }
}
