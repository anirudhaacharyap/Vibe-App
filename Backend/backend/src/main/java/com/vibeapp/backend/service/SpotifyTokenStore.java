package com.vibeapp.backend.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * SpotifyTokenStore — Manages Spotify access/refresh tokens in Redis.
 *
 * WHY REDIS AND NOT THE DATABASE?
 * Spotify access tokens expire in exactly 1 hour. Redis has built-in
 * TTL (Time-To-Live) on keys — when the TTL expires, Redis automatically
 * deletes the key. No cron job or cleanup query needed.
 *
 * We set access tokens to 55 minutes (5 min safety buffer) and
 * refresh tokens to 30 days (Spotify's maximum lifetime).
 */
@Service
public class SpotifyTokenStore {

    private final StringRedisTemplate redisTemplate;

    public SpotifyTokenStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Save both tokens after a successful OAuth exchange.
     */
    public void saveTokens(UUID userId, String accessToken, String refreshToken) {
        // Access token: 55 min TTL (Spotify expires at 60 min, 5 min buffer)
        redisTemplate.opsForValue().set(
                "spotify:access:" + userId,
                accessToken,
                Duration.ofMinutes(55)
        );

        // Refresh token: 30 day TTL (long-lived, used to get new access tokens)
        redisTemplate.opsForValue().set(
                "spotify:refresh:" + userId,
                refreshToken,
                Duration.ofDays(30)
        );
    }

    public Optional<String> getAccessToken(UUID userId) {
        return Optional.ofNullable(
                redisTemplate.opsForValue().get("spotify:access:" + userId)
        );
    }

    public Optional<String> getRefreshToken(UUID userId) {
        return Optional.ofNullable(
                redisTemplate.opsForValue().get("spotify:refresh:" + userId)
        );
    }

    public void clearTokens(UUID userId) {
        redisTemplate.delete("spotify:access:" + userId);
        redisTemplate.delete("spotify:refresh:" + userId);
    }

    /**
     * Save OAuth state to prevent CSRF attacks.
     */
    public void saveOauthState(String state, UUID userId) {
        redisTemplate.opsForValue().set(
                "spotify:oauth_state:" + state,
                userId.toString(),
                Duration.ofMinutes(15)
        );
    }

    /**
     * Retrieve the user ID from the OAuth state and delete the key.
     */
    public Optional<UUID> getAndRemoveUserIdFromState(String state) {
        String key = "spotify:oauth_state:" + state;
        String userIdStr = redisTemplate.opsForValue().get(key);
        if (userIdStr != null) {
            redisTemplate.delete(key);
            return Optional.of(UUID.fromString(userIdStr));
        }
        return Optional.empty();
    }
}
