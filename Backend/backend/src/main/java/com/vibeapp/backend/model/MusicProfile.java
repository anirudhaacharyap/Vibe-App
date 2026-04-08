package com.vibeapp.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * MusicProfile Entity — A stub entity for now that maps Spotify metadata.
 *
 * This entity stores a JSONB array of `topArtistsJson` so we don't have
 * to query the complicated ML APIs on every single profile load.
 */
@Entity
@Table(name = "music_profiles")
public class MusicProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    // We store arrays directly using PostGIS/PostgreSQL native JSONB format.
    @Column(name = "top_artists_json", columnDefinition = "jsonb")
    private String topArtistsJson;

    @Column(name = "spotify_id")
    private String spotifyId;

    @Column(name = "apple_music_id")
    private String appleMusicId;

    @Column(name = "last_synced")
    private LocalDateTime lastSynced;

    // --- Getters and Setters ---

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getTopArtistsJson() {
        return topArtistsJson;
    }

    public void setTopArtistsJson(String topArtistsJson) {
        this.topArtistsJson = topArtistsJson;
    }

    public String getSpotifyId() {
        return spotifyId;
    }

    public void setSpotifyId(String spotifyId) {
        this.spotifyId = spotifyId;
    }

    public String getAppleMusicId() {
        return appleMusicId;
    }

    public void setAppleMusicId(String appleMusicId) {
        this.appleMusicId = appleMusicId;
    }

    public LocalDateTime getLastSynced() {
        return lastSynced;
    }

    public void setLastSynced(LocalDateTime lastSynced) {
        this.lastSynced = lastSynced;
    }
}
