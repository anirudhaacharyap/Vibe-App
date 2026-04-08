package com.vibeapp.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibeapp.backend.dto.graphql.GraphQLCrossedPathDto;
import com.vibeapp.backend.dto.graphql.MatchStatusDto;
import com.vibeapp.backend.dto.graphql.MusicProfileDto;
import com.vibeapp.backend.dto.graphql.UserProfileDto;
import com.vibeapp.backend.model.Encounter;
import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.MusicProfile;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.EncounterRepository;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.MusicProfileRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProfileGraphQLService {

    private final UserRepository userRepository;
    private final EncounterRepository encounterRepository;
    private final MatchRepository matchRepository;
    private final MusicProfileRepository musicProfileRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProfileGraphQLService(UserRepository userRepository,
                                 EncounterRepository encounterRepository,
                                 MatchRepository matchRepository,
                                 MusicProfileRepository musicProfileRepository) {
        this.userRepository = userRepository;
        this.encounterRepository = encounterRepository;
        this.matchRepository = matchRepository;
        this.musicProfileRepository = musicProfileRepository;
    }

    /**
     * Aggregates four separate domain models into a single queryable GraphQL node.
     */
    public UserProfileDto getFullProfile(UUID targetUserId, UUID requesterId) {

        // 1. Fetch Target User
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("User not found: " + targetUserId));

        UserProfileDto dto = new UserProfileDto();
        dto.setId(targetUser.getId().toString());
        dto.setName(targetUser.getName());
        dto.setAge(targetUser.getAge());
        dto.setBio(targetUser.getBio());
        dto.setIntent(targetUser.getIntent());
        
        // Distance calculation deferred until later location-service enhancement
        dto.setDistanceMeters(null);

        // 2. Build MusicProfile branch
        MusicProfile musicEntity = musicProfileRepository.findByUserId(targetUserId).orElse(null);
        if (musicEntity != null) {
            MusicProfileDto musicDto = new MusicProfileDto();
            musicDto.setSpotifyLinked(musicEntity.getSpotifyId() != null);
            musicDto.setCompatibilityScore(0.5); // Placeholder for ML integration!
            musicDto.setSharedArtists(new ArrayList<>());
            
            // Unmarshal JSONB using Jackson
            if (musicEntity.getTopArtistsJson() != null) {
                try {
                    List<String> artists = objectMapper.readValue(
                        musicEntity.getTopArtistsJson(), new TypeReference<>() {}
                    );
                    musicDto.setTopArtists(artists);
                } catch (JsonProcessingException e) {
                    musicDto.setTopArtists(new ArrayList<>()); // Silent fallback
                }
            }
            dto.setMusicProfile(musicDto);
        } else {
            dto.setMusicProfile(null);
        }

        // 3. Build MatchStatus branch
        MatchStatusDto matchStatus = new MatchStatusDto();
        boolean exists = matchRepository.existsBetweenUsers(requesterId, targetUserId);
        matchStatus.setIsMatched(exists);
        if (exists) {
            // Pull real match record to snag matchId
            List<Match> myMatches = matchRepository.findAllByUserId(requesterId);
            Match theirMatch = myMatches.stream()
                 .filter(m -> m.getUserAId().equals(targetUserId) || m.getUserBId().equals(targetUserId))
                 .findFirst()
                 .orElse(null);
            
            if (theirMatch != null) {
                matchStatus.setMatchId(theirMatch.getId().toString());
                matchStatus.setMatchedAt(theirMatch.getMatchedAt().toString());
            }
        }
        dto.setMatchStatus(matchStatus);

        // 4. Build CrossedPaths (Encounters) branch
        List<Encounter> encounters = encounterRepository.findRevealedForUser(requesterId)
            .stream()
            .filter(e -> e.getUserAId().equals(targetUserId) || e.getUserBId().equals(targetUserId))
            .toList();

        List<GraphQLCrossedPathDto> paths = encounters.stream()
            .map(e -> new GraphQLCrossedPathDto(
                e.getId().toString(),
                e.getEncounteredAt().toString(),
                "Nearby"
            )).collect(Collectors.toList());

        dto.setCrossedPaths(paths);

        return dto;
    }

    /**
     * My Profile — Quick pass-through rendering of the same template
     */
    public UserProfileDto getMyProfile(UUID userId) {
        UserProfileDto me = getFullProfile(userId, userId);
        
        // Cannot cross paths with yourself or match yourself
        me.setCrossedPaths(new ArrayList<>());
        me.getMatchStatus().setIsMatched(false);
        me.getMatchStatus().setMatchId(null);
        
        return me;
    }
}
