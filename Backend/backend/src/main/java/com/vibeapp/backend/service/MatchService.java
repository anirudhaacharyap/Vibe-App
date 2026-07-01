package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.MatchDto;
import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
        List<MatchDto> matchDtos = new ArrayList<>();
        if (matches.isEmpty()) {
            return matchDtos;
        }

        // ⚡ Bolt: Prevent N+1 queries by batch fetching users
        List<UUID> otherUserIds = new ArrayList<>();
        for (Match match : matches) {
            UUID otherUserId = match.getUserAId().equals(userId)
                ? match.getUserBId()
                : match.getUserAId();
            otherUserIds.add(otherUserId);
        }

        final java.util.Map<UUID, User> otherUsers = userRepository.findAllById(otherUserIds)
            .stream()
            .collect(java.util.stream.Collectors.toMap(User::getId, (User u) -> u, (User a, User b) -> a));


        for (Match match : matches) {
            // Figure out who the OTHER person is in this match.
            // If I'm userA, the other person is userB, and vice versa.
            UUID otherUserId = match.getUserAId().equals(userId)
                ? match.getUserBId()
                : match.getUserAId();

            // Fetch the other user's profile from the database
            User otherUser = otherUsers.get(otherUserId);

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
