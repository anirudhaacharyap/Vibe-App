package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.SwipeRequest;
import com.vibeapp.backend.dto.SwipeResponse;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.SwipeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Swipe Controller — Handles swipe actions from the mobile app.
 *
 * POST /api/swipe — Process a swipe (like or pass).
 *
 * When the user swipes right (like) or left (pass) on a profile
 * card, the mobile app sends a POST request here. The server
 * records the swipe and checks for a mutual match.
 *
 * RESPONSE CODES:
 *   200 — Swipe processed (check "matched" field for match status)
 *   400 — Bad request (duplicate swipe, self-swipe, invalid user)
 */
@RestController
@RequestMapping("/api")
public class SwipeController {

    private final SwipeService swipeService;

    public SwipeController(SwipeService swipeService) {
        this.swipeService = swipeService;
    }

    /**
     * Process a swipe action.
     *
     * Request body example:
     *   { "swipedUserId": "uuid-of-other-user", "direction": "like" }
     *
     * Successful response (no match):
     *   { "matched": false, "matchId": null, "message": "Swipe recorded" }
     *
     * Successful response (match!):
     *   { "matched": true, "matchId": "uuid", "message": "It's a match!" }
     *
     * Error response (400):
     *   { "error": "Already swiped on this user" }
     */
    @PostMapping("/swipe")
    public ResponseEntity<?> swipe(@Valid @RequestBody SwipeRequest request) {
        // Get the currently authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        try {
            SwipeResponse response = swipeService.processSwipe(
                currentUser.getId(),
                request.getSwipedUserId(),
                request.getDirection()
            );
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            // Return 400 Bad Request with the error message
            // (duplicate swipe, self-swipe, user not found)
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error"));
        }
    }
}
