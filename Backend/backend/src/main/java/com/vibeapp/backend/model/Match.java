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
 * Match Entity — Records a mutual match between two users.
 *
 * A match is created when User A likes User B AND User B has
 * already liked User A (mutual swipe). At that point, both
 * users can start chatting.
 *
 * WHY STORE userAId / userBId AS PLAIN UUIDs?
 * For now we store them as UUID columns, NOT as JPA @ManyToOne
 * relationships. This keeps the entity simple. We'll add proper
 * JPA relationships with @ManyToOne and foreign keys later when
 * we need to navigate from a Match to the actual User objects.
 */
@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * The first user in this match pair.
     * Convention: userAId < userBId (alphabetical UUID order)
     * to avoid duplicate match records.
     */
    @Column(name = "user_a_id", nullable = false)
    private UUID userAId;

    /**
     * The second user in this match pair.
     */
    @Column(name = "user_b_id", nullable = false)
    private UUID userBId;

    /**
     * When the match was created (i.e., when the second swipe
     * completed the mutual like).
     */
    @Column(name = "matched_at", nullable = false, updatable = false)
    private LocalDateTime matchedAt;

    @PrePersist
    protected void onCreate() {
        this.matchedAt = LocalDateTime.now();
    }

    // --- Getters and Setters ---

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserAId() {
        return userAId;
    }

    public void setUserAId(UUID userAId) {
        this.userAId = userAId;
    }

    public UUID getUserBId() {
        return userBId;
    }

    public void setUserBId(UUID userBId) {
        this.userBId = userBId;
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public void setMatchedAt(LocalDateTime matchedAt) {
        this.matchedAt = matchedAt;
    }
}
