package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.MatchDto;
import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Match Service — Retrieves match details for a user.
 *
 * When the user opens their "Matches" screen, this service
 * fetches all their matches and enriches them with the
 * other user's profile information.
 */
@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    public MatchService(MatchRepository matchRepository,
                        UserRepository userRepository) {
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
    }

    /**
     * Get all matches for a user, with the other user's details.
     *
     * @param userId The currently authenticated user's UUID
     * @return List of MatchDto with the other user's profile info
     */
    public List<MatchDto> getMatchesForUser(UUID userId) {
        List<Match> matches = matchRepository.findAllByUserId(userId);

        // ⚡ Bolt Optimization: Fix N+1 query problem by batch fetching users
        // Instead of querying the database inside the loop for every single match,
        // we extract all the IDs and fetch them in one single query.

        List<UUID> otherUserIds = matches.stream()
            .map(match -> match.getUserAId().equals(userId) ? match.getUserBId() : match.getUserAId())
            .toList();

        // Fetch all other users in a single batched query and map them by ID for O(1) lookups
        Map<UUID, User> otherUsersMap = userRepository.findAllById(otherUserIds).stream()
            .collect(Collectors.toMap(User::getId, user -> user));

        List<MatchDto> matchDtos = new ArrayList<>();

        for (Match match : matches) {
            // Figure out who the OTHER person is in this match.
            // If I'm userA, the other person is userB, and vice versa.
            UUID otherUserId = match.getUserAId().equals(userId)
                ? match.getUserBId()
                : match.getUserAId();

            // O(1) lookup from memory instead of O(N) database queries
            User otherUser = otherUsersMap.get(otherUserId);

            // Skip if the other user was deleted (shouldn't happen,
            // but defensive coding)
            if (otherUser == null) {
                continue;
            }

            matchDtos.add(MatchDto.from(match, otherUser, userId));
        }

        return matchDtos;
    }
}
