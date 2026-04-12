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
import com.vibeapp.backend.grpc.MusicGrpcClient;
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
    private final MusicGrpcClient musicGrpcClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProfileGraphQLService(UserRepository userRepository,
                                 EncounterRepository encounterRepository,
                                 MatchRepository matchRepository,
                                 MusicProfileRepository musicProfileRepository,
                                 MusicGrpcClient musicGrpcClient) {
        this.userRepository = userRepository;
        this.encounterRepository = encounterRepository;
        this.matchRepository = matchRepository;
        this.musicProfileRepository = musicProfileRepository;
        this.musicGrpcClient = musicGrpcClient;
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
            
            // Parse target user's artists 
            List<String> targetArtists = new ArrayList<>();
            if (musicEntity.getTopArtistsJson() != null) {
                try {
                    targetArtists = objectMapper.readValue(
                        musicEntity.getTopArtistsJson(), new TypeReference<>() {}
                    );
                } catch (JsonProcessingException e) {
                    // Silent fallback
                }
            }
            musicDto.setTopArtists(targetArtists);

            // Compute real compatibility score via gRPC
            double compatibility = 0.0;
            List<String> sharedArtists = new ArrayList<>();
            try {
                MusicProfile requesterMusic = musicProfileRepository.findByUserId(requesterId).orElse(null);
                if (requesterMusic != null && requesterMusic.getMusicVectorJson() != null
                        && musicEntity.getMusicVectorJson() != null) {
                    // Parse both vectors
                    List<Double> vecADoubles = objectMapper.readValue(
                        requesterMusic.getMusicVectorJson(), new TypeReference<>() {});
                    List<Double> vecBDoubles = objectMapper.readValue(
                        musicEntity.getMusicVectorJson(), new TypeReference<>() {});

                    float[] vecA = new float[vecADoubles.size()];
                    float[] vecB = new float[vecBDoubles.size()];
                    for (int i = 0; i < vecADoubles.size(); i++) vecA[i] = vecADoubles.get(i).floatValue();
                    for (int i = 0; i < vecBDoubles.size(); i++) vecB[i] = vecBDoubles.get(i).floatValue();

                    compatibility = musicGrpcClient.score(vecA, vecB);

                    // Compute shared artists
                    List<String> requesterArtists = new ArrayList<>();
                    if (requesterMusic.getTopArtistsJson() != null) {
                        requesterArtists = objectMapper.readValue(
                            requesterMusic.getTopArtistsJson(), new TypeReference<>() {});
                    }
                    List<String> finalTargetArtists = targetArtists;
                    sharedArtists = requesterArtists.stream()
                        .filter(finalTargetArtists::contains)
                        .collect(Collectors.toList());
                }
            } catch (Exception e) {
                // Fallback to 0 compatibility
            }
            musicDto.setCompatibilityScore(compatibility);
            musicDto.setSharedArtists(sharedArtists);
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
