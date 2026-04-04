package com.vibeapp.backend.dto;

import com.vibeapp.backend.model.Message;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * MessageDto — REST response for chat history.
 *
 * When the mobile app opens a chat screen, it first loads
 * previous messages via REST (GET /api/chat/{matchId}/history),
 * THEN subscribes to the WebSocket topic for live updates.
 *
 * This DTO includes the sender's name so the UI can display
 * "Vibhas: Hey!" without making a separate API call.
 */
public class MessageDto {

    private UUID id;
    private UUID matchId;
    private UUID senderId;
    private String senderName;
    private String content;
    private LocalDateTime sentAt;

    /**
     * Factory method to create a MessageDto from a Message entity.
     * The senderName is passed separately because it's not stored
     * in the Message table — it lives in the users table.
     */
    public static MessageDto from(Message message, String senderName) {
        MessageDto dto = new MessageDto();
        dto.id = message.getId();
        dto.matchId = message.getMatchId();
        dto.senderId = message.getSenderId();
        dto.senderName = senderName;
        dto.content = message.getContent();
        dto.sentAt = message.getSentAt();
        return dto;
    }

    // --- Getters and Setters ---

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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
