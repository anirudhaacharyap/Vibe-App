package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.EventMemberDto;
import com.vibeapp.backend.dto.EventRoomDto;
import com.vibeapp.backend.model.EventRoomMember;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.EventRoomMemberRepository;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.UserRepository;
import com.vibeapp.backend.service.EventService;
import com.vibeapp.backend.service.SwipeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * EventController — REST endpoints for Event Mode.
 *
 * GET /api/events/active       → returns active event room or 204
 * GET /api/events/{id}/members → returns event members
 * POST /api/events/{id}/swipe  → event-scoped swiping
 */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final SwipeService swipeService;
    private final EventRoomMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;

    public EventController(EventService eventService,
                           SwipeService swipeService,
                           EventRoomMemberRepository memberRepository,
                           UserRepository userRepository,
                           MatchRepository matchRepository) {
        this.eventService = eventService;
        this.swipeService = swipeService;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
    }

    /**
     * Check if the current user is in an active Event Room.
     * Returns 204 No Content if no active event — Flutter interprets
     * this as "no active event near you".
     */
    @GetMapping("/active")
    public ResponseEntity<?> getActiveEvent() {
        UUID userId = getCurrentUserId();
        Optional<EventRoomDto> roomOpt = eventService.getActiveRoomForUser(userId);

        if (roomOpt.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(roomOpt.get());
    }

    /**
     * Get all members of a specific event room.
     * Validates the requesting user is actually a member.
     */
    @GetMapping("/{eventRoomId}/members")
    public ResponseEntity<?> getEventMembers(@PathVariable UUID eventRoomId) {
        UUID userId = getCurrentUserId();

        // Verify the requesting user is a member
        if (!memberRepository.existsByEventRoomIdAndUserId(eventRoomId, userId)) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "You are not a member of this event room"));
        }

        List<EventRoomMember> members = memberRepository.findByEventRoomId(eventRoomId);
        List<EventMemberDto> memberDtos = new ArrayList<>();

        for (EventRoomMember m : members) {
            if (m.getUserId().equals(userId)) continue; // Skip self

            Optional<User> userOpt = userRepository.findById(m.getUserId());
            if (userOpt.isPresent()) {
                User u = userOpt.get();
                boolean matched = matchRepository.existsBetweenUsers(userId, u.getId());
                memberDtos.add(new EventMemberDto(
                        u.getId(), u.getName(), u.getAge(), u.getIntent(), matched
                ));
            }
        }

        return ResponseEntity.ok(memberDtos);
    }

    /**
     * Event-scoped swipe — validates both users are in the same event room
     * before processing the swipe.
     */
    @PostMapping("/{eventRoomId}/swipe")
    public ResponseEntity<?> eventSwipe(@PathVariable UUID eventRoomId,
                                         @RequestBody Map<String, String> body) {
        UUID userId = getCurrentUserId();
        UUID swipedUserId = UUID.fromString(body.get("swipedUserId"));
        String direction = body.get("direction");

        // Verify both users are in the same event room
        if (!memberRepository.existsByEventRoomIdAndUserId(eventRoomId, userId)) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "You are not in this event room"));
        }
        if (!memberRepository.existsByEventRoomIdAndUserId(eventRoomId, swipedUserId)) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Target user is not in this event room"));
        }

        return ResponseEntity.ok(swipeService.processSwipe(userId, swipedUserId, direction));
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
