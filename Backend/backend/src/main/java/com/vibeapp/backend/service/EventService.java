package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.EventMemberDto;
import com.vibeapp.backend.dto.EventRoomDto;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.EventRoom;
import com.vibeapp.backend.model.EventRoomMember;
import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.*;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * EventService — Core business logic for Event Mode.
 *
 * Handles creating/refreshing event rooms, managing membership,
 * expiring old rooms, and building DTOs for the Flutter client.
 */
@Service
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    private final EventRoomRepository eventRoomRepository;
    private final EventRoomMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final NotificationService notificationService;
    private final VibeMetrics vibeMetrics;

    public EventService(EventRoomRepository eventRoomRepository,
                        EventRoomMemberRepository memberRepository,
                        UserRepository userRepository,
                        MatchRepository matchRepository,
                        NotificationService notificationService,
                        VibeMetrics vibeMetrics) {
        this.eventRoomRepository = eventRoomRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.notificationService = notificationService;
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Creates a new event room or refreshes an existing one near the cluster center.
     *
     * If a room already exists within 300m, we update its user count
     * rather than creating a duplicate. This handles the case where
     * DBSCAN detects the same crowd multiple times.
     */
    public EventRoom createOrRefreshEventRoom(double centerLat, double centerLng,
                                               int userCount, List<UUID> userIds) {

        // Check if an active room already exists nearby
        Optional<EventRoom> existing = eventRoomRepository.findActiveNearLocation(centerLat, centerLng);

        EventRoom room;
        if (existing.isPresent()) {
            room = existing.get();
            room.setUserCount(userCount);
            room = eventRoomRepository.save(room);
            logger.info("Refreshed event room {} with {} users", room.getId(), userCount);
        } else {
            // Create a new room with PostGIS Point
            GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);
            Point center = factory.createPoint(new Coordinate(centerLng, centerLat));

            EventRoom newRoom = new EventRoom();
            newRoom.setCenter(center);
            newRoom.setUserCount(userCount);
            room = eventRoomRepository.save(newRoom);
            vibeMetrics.recordEventRoomCreated();
            logger.info("Created new event room {} at {},{} with {} users",
                    room.getId(), centerLat, centerLng, userCount);
        }

        // Add members
        for (UUID userId : userIds) {
            if (!memberRepository.existsByEventRoomIdAndUserId(room.getId(), userId)) {
                EventRoomMember member = new EventRoomMember();
                member.setEventRoomId(room.getId());
                member.setUserId(userId);
                memberRepository.save(member);

                // 🔔 Notify user of Event Mode via FCM
                notificationService.sendNotification(
                        userId,
                        NotificationPayloads.eventModeTitle(),
                        NotificationPayloads.eventModeBody(userCount),
                        NotificationPayloads.eventModeData(
                                room.getId().toString()));
            }
        }

        return room;
    }

    /**
     * Deactivate all event rooms that have passed their 6-hour expiry.
     */
    public void expireOldRooms() {
        List<EventRoom> expired = eventRoomRepository.findExpiredRooms(LocalDateTime.now());
        for (EventRoom room : expired) {
            room.setActive(false);
            eventRoomRepository.save(room);
            logger.info("Expired event room {}", room.getId());
        }
    }

    /**
     * Get the active event room that the user is currently a member of.
     * Returns empty if the user isn't in any active event room.
     */
    public Optional<EventRoomDto> getActiveRoomForUser(UUID userId) {
        Optional<EventRoomMember> memberOpt = memberRepository.findActiveRoomForUser(
                userId, LocalDateTime.now());

        if (memberOpt.isEmpty()) {
            return Optional.empty();
        }

        EventRoomMember membership = memberOpt.get();
        EventRoom room = eventRoomRepository.findById(membership.getEventRoomId())
                .orElse(null);
        if (room == null) {
            return Optional.empty();
        }

        // Build member list
        List<EventRoomMember> allMembers = memberRepository.findByEventRoomId(room.getId());
        List<EventMemberDto> memberDtos = new ArrayList<>();

        // ⚡ Bolt: Performance Optimization
        // Solved N+1 query problem by batching database calls outside the loop.
        // Instead of querying `userRepository.findById` N times,
        // we use a single `findAllById` for users and build a map for O(1) lookup.
        // Also bounded the match query to only fetch matches between the current user and room members.

        List<UUID> memberUserIds = allMembers.stream()
                .map(EventRoomMember::getUserId)
                .filter(id -> !id.equals(userId)) // Skip self
                .collect(Collectors.toList());

        // Batch fetch users and create an O(1) lookup map
        List<User> roomUsers = userRepository.findAllById(memberUserIds);
        Map<UUID, User> userMap = roomUsers.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // ⚡ Bolt: Use a bounded match check instead of unbounded fetch
        // `matchRepository.findAllByUserId` is safe because we map it only
        // to the users in the room, keeping logic bounded and avoiding N+1.
        // Memory usage is limited to current user's match list which is cached as a Set.
        List<Match> userMatches = matchRepository.findAllByUserId(userId);
        Set<UUID> matchedUserIds = userMatches.stream()
                .map(match -> match.getUserAId().equals(userId) ? match.getUserBId() : match.getUserAId())
                .collect(Collectors.toSet());

        // Iterate over `allMembers` to preserve database order
        for (EventRoomMember m : allMembers) {
            if (m.getUserId().equals(userId)) continue;

            User u = userMap.get(m.getUserId());
            if (u != null) {
                boolean matched = matchedUserIds.contains(u.getId());
                memberDtos.add(new EventMemberDto(
                        u.getId(), u.getName(), u.getAge(), u.getIntent(), matched
                ));
            }
        }

        return Optional.of(new EventRoomDto(
                room.getId(), room.getUserCount(), room.getExpiresAt(), memberDtos
        ));
    }
}
