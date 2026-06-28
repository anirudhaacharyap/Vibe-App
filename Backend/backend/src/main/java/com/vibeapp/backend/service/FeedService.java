package com.vibeapp.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibeapp.backend.dto.FeedCardDto;
import com.vibeapp.backend.grpc.MusicGrpcClient;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.MusicProfile;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.model.EventRoomMember;
import com.vibeapp.backend.repository.EventRoomMemberRepository;
import com.vibeapp.backend.repository.MusicProfileRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Feed Service — Generates the swipe feed for a user.
 *
 * The feed shows nearby users ranked by a combination of
 * proximity and REAL music taste similarity via gRPC.
 *
 * HOW IT WORKS:
 *   1. Query PostgreSQL/PostGIS for users within 15 km
 *   2. Fetch music vectors for current user + all nearby users
 *   3. Call BatchScore via gRPC ONE TIME (not N times!)
 *   4. Compute finalScore = 0.4 * proximity + 0.6 * musicScore
 *   5. Sort by finalScore descending (best matches first)
 *   6. Return the top N results
 */
@Service
public class FeedService {

    private static final Logger logger = LoggerFactory.getLogger(FeedService.class);
    private static final double DEFAULT_RADIUS_METERS = 15_000;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final UserRepository userRepository;
    private final MusicProfileRepository musicProfileRepository;
    private final MusicGrpcClient musicGrpcClient;
    private final EventRoomMemberRepository eventRoomMemberRepository;
    private final VibeMetrics vibeMetrics;

    public FeedService(UserRepository userRepository,
                       MusicProfileRepository musicProfileRepository,
                       MusicGrpcClient musicGrpcClient,
                       EventRoomMemberRepository eventRoomMemberRepository,
                       VibeMetrics vibeMetrics) {
        this.userRepository = userRepository;
        this.musicProfileRepository = musicProfileRepository;
        this.musicGrpcClient = musicGrpcClient;
        this.eventRoomMemberRepository = eventRoomMemberRepository;
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Get the swipe feed for the current user.
     */
    public List<FeedCardDto> getFeed(UUID currentUserId,
                                     double lat,
                                     double lng,
                                     int limit) {

        long feedStart = System.currentTimeMillis();

        // Step 1: Run the PostGIS spatial query
        long queryStart = System.currentTimeMillis();
        List<Object[]> rows = userRepository.findUsersWithinDistance(
            lat, lng, DEFAULT_RADIUS_METERS, currentUserId
        );
        vibeMetrics.recordPostGisQuery(System.currentTimeMillis() - queryStart);

        if (rows.isEmpty()) {
            return new ArrayList<>();
        }

        // Step 2: Parse nearby users
        List<User> nearbyUsers = new ArrayList<>();
        List<Double> distances = new ArrayList<>();
        List<UUID> nearbyUserIds = new ArrayList<>();

        for (Object[] row : rows) {
            User user = new User();
            UUID userId = (UUID) row[0];
            user.setId(userId);
            user.setName((String) row[1]);
            user.setAge((Integer) row[2]);
            user.setBio((String) row[3]);
            user.setIntent((String) row[4]);
            nearbyUsers.add(user);
            distances.add(((Number) row[5]).doubleValue());
            nearbyUserIds.add(userId);
        }

        // Step 3: Fetch music vectors
        Optional<MusicProfile> myProfileOpt = musicProfileRepository.findByUserId(currentUserId);
        List<Float> myVector;

        if (myProfileOpt.isPresent() && myProfileOpt.get().getMusicVectorJson() != null) {
            myVector = parseVector(myProfileOpt.get().getMusicVectorJson());
        } else {
            // User hasn't linked Spotify — use default near-zero vector
            myVector = defaultVector();
        }

        // ⚡ Bolt: Batch fetch MusicProfiles instead of N+1 queries
        final Map<UUID, MusicProfile> profileMap;
        if (!nearbyUserIds.isEmpty()) {
            List<MusicProfile> profiles = musicProfileRepository.findByUserIdIn(nearbyUserIds);
            profileMap = profiles.stream().collect(Collectors.toMap(
                    (MusicProfile p) -> p.getUserId(),
                    (MusicProfile p) -> p,
                    (MusicProfile a, MusicProfile b) -> a
            ));
        } else {
            profileMap = Collections.emptyMap();
        }

        List<List<Float>> theirVectors = nearbyUsers.stream()
                .map((User u) -> {
                    MusicProfile mp = profileMap.get(u.getId());
                    return mp != null ? parseVector(mp.getMusicVectorJson()) : defaultVector();
                })
                .collect(Collectors.toList());

        // Step 4: Call BatchScore via gRPC ONE TIME
        List<Float> musicScores;
        try {
            musicScores = musicGrpcClient.batchScore(myVector, theirVectors);
        } catch (Exception e) {
            // gRPC service unavailable — fall back to 0.5 placeholders
            logger.warn("gRPC BatchScore failed, using placeholder scores: {}", e.getMessage());
            musicScores = new ArrayList<>(Collections.nCopies(nearbyUsers.size(), 0.5f));
        }

        // Step 5: Check if current user is in an active event room
        Optional<EventRoomMember> myEventRoom = eventRoomMemberRepository
                .findActiveRoomForUser(currentUserId, java.time.LocalDateTime.now());
        UUID myEventRoomId = myEventRoom.map(EventRoomMember::getEventRoomId).orElse(null);

        // ⚡ Bolt: Batch fetch EventRoomMembers to avoid N+1 query
        final Set<UUID> usersInSameEvent;
        if (myEventRoomId != null && !nearbyUserIds.isEmpty()) {
            List<EventRoomMember> commonMembers = eventRoomMemberRepository
                    .findByEventRoomIdAndUserIdIn(myEventRoomId, nearbyUserIds);
            usersInSameEvent = commonMembers.stream()
                    .map((EventRoomMember m) -> m.getUserId())
                    .collect(Collectors.toSet());
        } else {
            usersInSameEvent = Collections.emptySet();
        }

        // Step 6: Build feed cards with real music scores + event boost
        List<FeedCardDto> feedCards = new ArrayList<>();
        for (int i = 0; i < nearbyUsers.size(); i++) {
            double musicScore = musicScores.size() > i
                    ? musicScores.get(i) : 0.5;
            FeedCardDto card = FeedCardDto.from(
                    nearbyUsers.get(i), distances.get(i), musicScore
            );

            // Boost score if both users are in the same event room
            if (myEventRoomId != null) {
                boolean inSameEvent = usersInSameEvent.contains(nearbyUsers.get(i).getId());
                if (inSameEvent) {
                    card.setInSameEvent(true);
                    card.setFinalScore(Math.min(1.0, card.getFinalScore() + 0.3));
                }
            }

            feedCards.add(card);
        }

        // Step 6: Sort by finalScore descending
        feedCards.sort(Comparator.comparingDouble(FeedCardDto::getFinalScore).reversed());

        if (feedCards.size() > limit) {
            vibeMetrics.recordFeedGeneration(System.currentTimeMillis() - feedStart);
            return feedCards.subList(0, limit);
        }
        vibeMetrics.recordFeedGeneration(System.currentTimeMillis() - feedStart);
        return feedCards;
    }

    /**
     * Parses a JSON array string into a List<Float>.
     * Returns defaultVector() if the input is null or malformed.
     */
    private List<Float> parseVector(String json) {
        if (json == null || json.isBlank()) {
            return defaultVector();
        }
        try {
            List<Double> doubles = objectMapper.readValue(json, new TypeReference<>() {});
            return doubles.stream()
                    .map(Double::floatValue)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.warn("Failed to parse vector JSON: {}", e.getMessage());
            return defaultVector();
        }
    }

    /**
     * Returns a near-zero vector that scores low similarity with everyone.
     * Used when a user hasn't linked Spotify yet.
     */
    private List<Float> defaultVector() {
        return new ArrayList<>(Collections.nCopies(100, 0.01f));
    }
}
