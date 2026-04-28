package com.example.chatapp.repository;

import com.example.chatapp.model.ChatChannel;
import com.example.chatapp.model.ChatMessage;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByChannelOrderByCreatedAtDesc(ChatChannel channel, Pageable pageable);

    @Query("select m from ChatMessage m where m.channel = :channel and ((m.sender = :user and m.recipient = :other) or (m.sender = :other and m.recipient = :user)) order by m.createdAt desc")
    List<ChatMessage> findConversation(
        @Param("channel") ChatChannel channel,
        @Param("user") String user,
        @Param("other") String other,
        Pageable pageable
    );
}
