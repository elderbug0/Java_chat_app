package com.example.chatapp.dto;

import com.example.chatapp.model.ChatChannel;
import com.example.chatapp.model.ChatMessage;
import java.time.Instant;

public class ChatMessagePayload {
    private Long id;
    private ChatChannel channel;
    private String sender;
    private String recipient;
    private String content;
    private Instant createdAt;

    public static ChatMessagePayload from(ChatMessage message) {
        ChatMessagePayload payload = new ChatMessagePayload();
        payload.setId(message.getId());
        payload.setChannel(message.getChannel());
        payload.setSender(message.getSender());
        payload.setRecipient(message.getRecipient());
        payload.setContent(message.getContent());
        payload.setCreatedAt(message.getCreatedAt());
        return payload;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ChatChannel getChannel() {
        return channel;
    }

    public void setChannel(ChatChannel channel) {
        this.channel = channel;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
