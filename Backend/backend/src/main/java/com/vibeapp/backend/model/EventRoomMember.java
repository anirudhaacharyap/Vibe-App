package com.vibeapp.backend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EventRoomMember — Tracks which users are in which event room.
 *
 * Each row represents one user's membership in one event room.
 * The unique constraint on (event_room_id, user_id) prevents
 * the same user from being added twice to the same room.
 */
@Entity
@Table(name = "event_room_members",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"event_room_id", "user_id"}))
public class EventRoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "event_room_id", nullable = false)
    private UUID eventRoomId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() {
        this.joinedAt = LocalDateTime.now();
    }

    // --- Getters and Setters ---

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getEventRoomId() { return eventRoomId; }
    public void setEventRoomId(UUID eventRoomId) { this.eventRoomId = eventRoomId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
}
