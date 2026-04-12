package com.vibeapp.backend.controller;

import com.vibeapp.backend.model.EventRoom;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.UserRepository;
import com.vibeapp.backend.service.EventService;
import com.vibeapp.backend.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DevController — Debug endpoints for testing Event Mode
 * without needing 15 real users.
 *
 * REMOVE BEFORE PRODUCTION — gated by app.dev-mode flag.
 */
@RestController
@RequestMapping("/api/dev")
public class DevController {

    private static final Logger logger = LoggerFactory.getLogger(DevController.class);

    @Value("${app.dev-mode:false}")
    private boolean devMode;

    private final EventService eventService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public DevController(EventService eventService,
                         UserRepository userRepository,
                         NotificationService notificationService) {
        this.eventService = eventService;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    /**
     * Creates a fake event room at the given coordinates with the current
     * user as a member. Useful for testing the Flutter Event Mode UI.
     *
     * POST /api/dev/simulate-event
     * Body: { "lat": 12.9352, "lng": 77.6245 }
     */
    @PostMapping("/simulate-event")
    public ResponseEntity<?> simulateEvent(@RequestBody Map<String, Double> body) {
        if (!devMode) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Dev mode is not enabled"));
        }

        UUID userId = getCurrentUserId();
        double lat = body.getOrDefault("lat", 12.9352);
        double lng = body.getOrDefault("lng", 77.6245);

        EventRoom room = eventService.createOrRefreshEventRoom(
                lat, lng, 1, List.of(userId)
        );

        logger.info("Simulated event room {} for user {} at {},{}", 
                room.getId(), userId, lat, lng);

        return ResponseEntity.ok(Map.of(
                "eventRoomId", room.getId(),
                "message", "Simulated event room created",
                "expiresAt", room.getExpiresAt().toString()
        ));
    }

    /**
     * Test push notification for a user.
     * Expected behavior: if FCM token is null → logs "skipping push".
     * If FCM token is fake → logs an FCM error gracefully.
     *
     * POST /api/dev/test-notification
     * Body: { "userId": "UUID" }
     */
    @PostMapping("/test-notification")
    public ResponseEntity<?> testNotification(@RequestBody Map<String, String> body) {
        if (!devMode) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Dev mode is not enabled"));
        }

        UUID userId = UUID.fromString(body.get("userId"));
        notificationService.sendNotification(
                userId,
                "Test Notification",
                "This is a test push from Vibe App",
                Map.of("type", "TEST", "navigate", "home")
        );

        return ResponseEntity.ok(Map.of(
                "message", "Test notification sent (check console for result)"
        ));
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
