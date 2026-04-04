package com.vibeapp.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Message Entity — A single chat message within a match.
 *
 * Once two users match, they can exchange messages.
 * Each message belongs to a specific match and has a sender.
 *
 * Messages are stored in the database so users can see
 * their chat history when they reopen the app. The REST
 * endpoint loads past messages; new messages arrive live
 * via WebSocket.
 */
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Which match this message belongs to.
     * This links the message to the conversation between
     * two specific users.
     */
    @Column(name = "match_id", nullable = false)
    private UUID matchId;

    /**
     * Who sent this message.
     */
    @Column(name = "sender_id", nullable = false)
    private UUID senderId;

    /**
     * The message text. Using columnDefinition = "TEXT" instead
     * of the default VARCHAR(255) because chat messages can be
     * longer than 255 characters.
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * When the message was sent. Auto-set by @PrePersist.
     */
    @Column(name = "sent_at", nullable = false, updatable = false)
    private LocalDateTime sentAt;

    @PrePersist
    protected void onCreate() {
        this.sentAt = LocalDateTime.now();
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
