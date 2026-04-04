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
 * Swipe Entity — Records every swipe action a user makes.
 *
 * When User A sees User B's profile card, they can:
 *   - Swipe RIGHT (direction = "like")  → interested
 *   - Swipe LEFT  (direction = "pass")  → not interested
 *
 * We store every swipe so we can:
 *   1. Check if a mutual like exists (→ create a Match)
 *   2. Avoid showing already-swiped profiles again
 *   3. Analytics (like-to-match ratio, etc.)
 */
@Entity
@Table(name = "swipes")
public class Swipe {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * The user who performed the swipe action.
     */
    @Column(name = "swiper_id", nullable = false)
    private UUID swiperId;

    /**
     * The user whose profile was being viewed (swiped on).
     */
    @Column(name = "swiped_id", nullable = false)
    private UUID swipedId;

    /**
     * The swipe direction: "like" or "pass".
     */
    @Column(name = "direction", nullable = false)
    private String direction;

    /**
     * When the swipe happened.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // --- Getters and Setters ---

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSwiperId() {
        return swiperId;
    }

    public void setSwiperId(UUID swiperId) {
        this.swiperId = swiperId;
    }

    public UUID getSwipedId() {
        return swipedId;
    }

    public void setSwipedId(UUID swipedId) {
        this.swipedId = swipedId;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
