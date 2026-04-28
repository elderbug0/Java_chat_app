package com.example.chatapp.controller;

import com.example.chatapp.dto.ChatMessagePayload;
import com.example.chatapp.model.ChatChannel;
import com.example.chatapp.model.ChatMessage;
import com.example.chatapp.repository.ChatMessageRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/messages")
public class ChatHistoryController {
    private final ChatMessageRepository chatMessageRepository;

    public ChatHistoryController(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    @GetMapping("/public")
    public List<ChatMessagePayload> getPublicMessages(
        @RequestParam(defaultValue = "50") int limit
    ) {
        int safeLimit = clampLimit(limit);
        List<ChatMessage> messages = chatMessageRepository
            .findByChannelOrderByCreatedAtDesc(ChatChannel.PUBLIC, PageRequest.of(0, safeLimit));

        return messages.stream().map(ChatMessagePayload::from).toList();
    }

    @GetMapping("/private/{username}")
    public List<ChatMessagePayload> getPrivateMessages(
        @PathVariable String username,
        @RequestParam(defaultValue = "50") int limit,
        Principal principal
    ) {
        if (principal == null || principal.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        int safeLimit = clampLimit(limit);
        List<ChatMessage> messages = chatMessageRepository.findConversation(
            ChatChannel.PRIVATE,
            principal.getName(),
            username,
            PageRequest.of(0, safeLimit)
        );

        return messages.stream().map(ChatMessagePayload::from).toList();
    }

    private int clampLimit(int limit) {
        if (limit < 1) {
            return 1;
        }
        if (limit > 200) {
            return 200;
        }
        return limit;
    }
}
