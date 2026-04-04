package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.FeedCardDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.FeedService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Feed Controller — Returns the swipe feed for the current user.
 *
 * GET /api/feed?lat=12.9352&lng=77.6245&limit=20
 *
 * The feed shows nearby users ranked by proximity and music taste.
 * Requires a valid JWT token (protected by SecurityConfig).
 *
 * QUERY PARAMETERS:
 *   lat   — User's current latitude  (required)
 *   lng   — User's current longitude (required)
 *   limit — Max results to return     (optional, default 20)
 *
 * WHY PASS lat/lng AS QUERY PARAMS INSTEAD OF USING STORED LOCATION?
 * The user's location is constantly changing. The stored location
 * might be stale. By passing fresh coordinates from the phone's GPS,
 * we always get the most accurate feed. The stored location is for
 * OTHER users to find YOU; the query params are for YOU to find THEM.
 */
@RestController
@RequestMapping("/api")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    /**
     * Get the swipe feed.
     *
     * Example request:
     *   GET /api/feed?lat=12.9352&lng=77.6245&limit=10
     *   Authorization: Bearer eyJhbGciOi...
     *
     * Example response:
     *   [
     *     {
     *       "id": "uuid...",
     *       "name": "Vibhas",
     *       "age": 21,
     *       "bio": null,
     *       "intent": "friends",
     *       "distanceMeters": 4823.45,
     *       "musicScore": 0.5,
     *       "finalScore": 0.67
     *     }
     *   ]
     */
    @GetMapping("/feed")
    public ResponseEntity<List<FeedCardDto>> getFeed(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "20") int limit) {

        // Get the currently authenticated user from the security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        List<FeedCardDto> feed = feedService.getFeed(
            currentUser.getId(), lat, lng, limit
        );

        return ResponseEntity.ok(feed);
    }
}
