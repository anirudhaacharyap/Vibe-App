package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.EventMemberDto;
import com.vibeapp.backend.dto.EventRoomDto;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.EventRoom;
import com.vibeapp.backend.model.EventRoomMember;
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
import java.util.Optional;
import java.util.UUID;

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

        // Collect member IDs to fetch in batch
        List<UUID> memberUserIds = new ArrayList<>();
        for (EventRoomMember m : allMembers) {
            if (!m.getUserId().equals(userId)) {
                memberUserIds.add(m.getUserId());
            }
        }

        // Fetch users and matches in batch
        List<User> users = userRepository.findAllById(memberUserIds);
        List<com.vibeapp.backend.model.Match> matches = matchRepository.findAllByUserId(userId);

        // Map users by ID to preserve the original member order
        java.util.Map<UUID, User> userMap = new java.util.HashMap<>();
        for (User u : users) {
            userMap.put(u.getId(), u);
        }

        // Pre-compute matched user IDs for O(1) lookup
        java.util.Set<UUID> matchedUserIds = new java.util.HashSet<>();
        for (com.vibeapp.backend.model.Match m : matches) {
            matchedUserIds.add(m.getUserAId().equals(userId) ? m.getUserBId() : m.getUserAId());
        }

        // Iterate over the original list to preserve order
        for (EventRoomMember m : allMembers) {
            if (m.getUserId().equals(userId)) continue; // Skip self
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
