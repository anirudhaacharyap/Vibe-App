package com.vibeapp.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for swipe actions.
 *
 * The mobile app sends this when a user swipes left or right
 * on a profile card in the feed.
 *
 * swipedUserId = the profile they're looking at
 * direction    = "like" (swipe right) or "pass" (swipe left)
 */
public class SwipeRequest {

    @NotNull(message = "swipedUserId is required")
    private UUID swipedUserId;

    @NotBlank(message = "direction is required (\"like\" or \"pass\")")
    private String direction;

    // --- Getters and Setters ---

    public UUID getSwipedUserId() {
        return swipedUserId;
    }

    public void setSwipedUserId(UUID swipedUserId) {
        this.swipedUserId = swipedUserId;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }
}
