package com.vibeapp.backend.scheduler;

import com.vibeapp.backend.model.MusicProfile;
import com.vibeapp.backend.repository.MusicProfileRepository;
import com.vibeapp.backend.service.SpotifyOAuthService;
import com.vibeapp.backend.service.SpotifyTokenStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * MusicSyncScheduler — Nightly re-sync of all Spotify-linked profiles.
 *
 * Runs at 2 AM every day to refresh artists and re-vectorize.
 * This keeps music taste vectors current as users evolve their listening.
 *
 * @Scheduled cron format: second minute hour day month weekday
 *   "0 0 2 * * *" = At 02:00:00 every day
 */
@Component
@EnableScheduling
public class MusicSyncScheduler {

    private static final Logger logger = LoggerFactory.getLogger(MusicSyncScheduler.class);

    private final MusicProfileRepository musicProfileRepository;
    private final SpotifyOAuthService spotifyOAuthService;
    private final SpotifyTokenStore tokenStore;

    public MusicSyncScheduler(MusicProfileRepository musicProfileRepository,
                              SpotifyOAuthService spotifyOAuthService,
                              SpotifyTokenStore tokenStore) {
        this.musicProfileRepository = musicProfileRepository;
        this.spotifyOAuthService = spotifyOAuthService;
        this.tokenStore = tokenStore;
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void syncAllMusicProfiles() {
        logger.info("Starting daily music sync...");

        List<MusicProfile> linkedProfiles = musicProfileRepository.findAll()
                .stream()
                .filter(p -> p.getSpotifyId() != null)
                .toList();

        int synced = 0;
        for (MusicProfile profile : linkedProfiles) {
            UUID userId = profile.getUserId();
            try {
                // Try to get existing access token
                Optional<String> accessTokenOpt = tokenStore.getAccessToken(userId);
                String accessToken;

                if (accessTokenOpt.isPresent()) {
                    accessToken = accessTokenOpt.get();
                } else {
                    // Try to refresh
                    accessToken = spotifyOAuthService.refreshAccessToken(userId);
                }

                spotifyOAuthService.callFetchTopArtists(userId, accessToken);
                synced++;
                logger.info("Synced music profile for user {}", userId);

            } catch (Exception e) {
                logger.warn("Failed to sync music for user {}: {}", userId, e.getMessage());
            }
        }

        logger.info("Daily music sync complete: {} users synced", synced);
    }
}
