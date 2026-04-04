package com.vibeapp.backend.dto;

import java.util.UUID;

/**
 * Response DTO for swipe actions.
 *
 * After a swipe is processed, the client needs to know:
 *   1. Was it a match? (matched = true/false)
 *   2. If matched, what's the match ID? (for navigating to chat)
 *   3. A human-readable message for the UI
 */
public class SwipeResponse {

    private boolean matched;
    private UUID matchId;
    private String message;

    public SwipeResponse(boolean matched, UUID matchId, String message) {
        this.matched = matched;
        this.matchId = matchId;
        this.message = message;
    }

    // --- Getters ---

    public boolean isMatched() {
        return matched;
    }

    public UUID getMatchId() {
        return matchId;
    }

    public String getMessage() {
        return message;
    }
}
