package com.vibeapp.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ChatMessage DTO — The payload that flows through WebSocket.
 *
 * This is the SAME class used for BOTH directions:
 *   1. Client → Server: when sending a message
 *   2. Server → Client: when broadcasting to subscribers
 *
 * WHY A NO-ARGS CONSTRUCTOR IS REQUIRED:
 * When a WebSocket message arrives as JSON, Jackson needs to
 * deserialize it into this object. Jackson's default strategy:
 *   1. Create an empty object using the no-args constructor
 *   2. Call setters for each JSON field
 * Without a no-args constructor, Jackson throws:
 *   "Could not find acceptable representation"
 * This is the #1 WebSocket serialization error.
 */
public class ChatMessage {

    private UUID matchId;
    private UUID senderId;
    private String senderName;
    private String content;
    private LocalDateTime sentAt;

    // Required by Jackson for WebSocket deserialization
    public ChatMessage() {}

    public ChatMessage(UUID matchId, UUID senderId, String senderName,
                       String content, LocalDateTime sentAt) {
        this.matchId = matchId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.content = content;
        this.sentAt = sentAt;
    }

    // --- Getters and Setters ---

    public UUID getMatchId() {
        return matchId;
    }

    public void setMatchId(UUID matchId) {
        this.matchId = matchId;
    }

    public UUID getSenderId() {
        return senderId;
    }

    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
