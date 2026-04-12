package com.vibeapp.backend.model;

import jakarta.persistence.*;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EventRoom — A temporary discovery room created when DBSCAN detects
 * 15+ users clustered within ~200 metres.
 *
 * Think of it as a pop-up venue in the database:
 *   - Created automatically when a crowd is detected
 *   - Expires after 6 hours (concert/event typically lasts 3-5h)
 *   - Users inside see ONLY each other in Event Mode
 *   - After expiry, the room is deactivated permanently
 */
@Entity
@Table(name = "event_rooms")
public class EventRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Geographic center of the cluster detected by DBSCAN.
     * Stored as a PostGIS Point with SRID 4326 (WGS84/GPS).
     */
    @Column(name = "center", columnDefinition = "geometry(Point,4326)")
    private Point center;

    @Column(name = "user_count", nullable = false)
    private Integer userCount;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusHours(6);
    }

    // --- Getters and Setters ---

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Point getCenter() { return center; }
    public void setCenter(Point center) { this.center = center; }

    public Integer getUserCount() { return userCount; }
    public void setUserCount(Integer userCount) { this.userCount = userCount; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
