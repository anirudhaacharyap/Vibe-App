package com.vibeapp.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Encounter Entity — A moment when two users crossed paths in the real world.
 *
 * An encounter is generated asynchronously in the background via Kafka.
 * It is initally hidden (revealed = false). After a 4 hour delay via Redis,
 * the Encounter is set to revealed = true and exposed to users.
 */
@Entity
@Table(name = "encounters")
public class Encounter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_a_id", nullable = false)
    private UUID userAId;

    @Column(name = "user_b_id", nullable = false)
    private UUID userBId;

    /**
     * Approximate location rounded to ~100m grid for privacy.
     * Uses PostGIS geometry to enable spatial indexing if required.
     */
    @Column(name = "location_approx", columnDefinition = "geometry(Point,4326)")
    private Point locationApprox;

    /**
     * Source of the encounter metric, e.g., "gps" or "ble".
     */
    @Column(name = "source", nullable = false)
    private String source;

    /**
     * Whether the encounter has lived out its 4 hour delay and 
     * is ready to be shown to the users.
     */
    @Column(name = "revealed", nullable = false)
    private boolean revealed = false;

    @Column(name = "encountered_at", nullable = false, updatable = false)
    private LocalDateTime encounteredAt;

    @Column(name = "reveal_at", nullable = false)
    private LocalDateTime revealAt;

    @PrePersist
    protected void onCreate() {
        this.encounteredAt = LocalDateTime.now();
        // Delay interval configurable, currently set to 4 hours natively
        this.revealAt = this.encounteredAt.plusHours(4);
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

    public Point getLocationApprox() {
        return locationApprox;
    }

    public void setLocationApprox(Point locationApprox) {
        this.locationApprox = locationApprox;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
    }

    public LocalDateTime getEncounteredAt() {
        return encounteredAt;
    }

    public void setEncounteredAt(LocalDateTime encounteredAt) {
        this.encounteredAt = encounteredAt;
    }

    public LocalDateTime getRevealAt() {
        return revealAt;
    }

    public void setRevealAt(LocalDateTime revealAt) {
        this.revealAt = revealAt;
    }
}
