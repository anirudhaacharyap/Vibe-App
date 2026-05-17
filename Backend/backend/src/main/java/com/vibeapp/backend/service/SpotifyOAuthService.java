package com.vibeapp.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibeapp.backend.model.MusicProfile;
import com.vibeapp.backend.repository.MusicProfileRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.vibeapp.backend.grpc.MusicGrpcClient;

import java.time.LocalDateTime;
import java.util.*;

/**
 * SpotifyOAuthService — Handles the entire Spotify OAuth 2.0 flow.
 *
 * OAUTH 2.0 FLOW (simplified):
 *   1. We redirect user to Spotify's login page
 *   2. User logs in and clicks "Agree"
 *   3. Spotify redirects back to our callback with an authorization CODE
 *   4. We exchange that code for access + refresh TOKENS
 *   5. We use the access token to call Spotify's API
 *
 * The "state" parameter carries our userId through the redirect, so
 * when Spotify calls back, we know which user just logged in.
 */
@Service
public class SpotifyOAuthService {

    private static final Logger logger = LoggerFactory.getLogger(SpotifyOAuthService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${spotify.client-id}")
    private String clientId;

    @Value("${spotify.client-secret}")
    private String clientSecret;

    @Value("${spotify.redirect-uri}")
    private String redirectUri;

    @Value("${spotify.auth-url}")
    private String authUrl;

    @Value("${spotify.token-url}")
    private String tokenUrl;

    @Value("${spotify.top-artists-url}")
    private String topArtistsUrl;

    private final RestTemplate restTemplate;
    private final SpotifyTokenStore tokenStore;
    private final MusicProfileRepository musicProfileRepository;
    private final UserRepository userRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final MusicGrpcClient musicGrpcClient;

    public SpotifyOAuthService(RestTemplate restTemplate,
                               SpotifyTokenStore tokenStore,
                               MusicProfileRepository musicProfileRepository,
                               UserRepository userRepository,
                               KafkaTemplate<String, Object> kafkaTemplate,
                               MusicGrpcClient musicGrpcClient) {
        this.restTemplate = restTemplate;
        this.tokenStore = tokenStore;
        this.musicProfileRepository = musicProfileRepository;
        this.userRepository = userRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.musicGrpcClient = musicGrpcClient;
    }

    /**
     * Build the Spotify authorization URL that the client opens in a browser.
     *
     * Scopes:
     *   user-top-read           → needed to GET /me/top/artists
     *   user-read-recently-played → needed for future "recently played" features
     */
    public String buildAuthorizationUrl(UUID userId) {
        String state = UUID.randomUUID().toString();
        tokenStore.saveOauthState(state, userId);

        return UriComponentsBuilder.fromUriString(authUrl)
                .queryParam("client_id", clientId)
                .queryParam("response_type", "code")
                .queryParam("redirect_uri", redirectUri)
                .queryParam("scope", "user-top-read user-read-recently-played")
                .queryParam("state", state)
                .build()
                .toUriString();
    }

    /**
     * Called when Spotify redirects to /api/music/callback.
     *
     * Steps:
     *   1. Exchange the authorization code for tokens
     *   2. Save tokens in Redis
     *   3. Immediately fetch top artists
     *   4. Save Spotify user info to MusicProfile
     */
    public void handleCallback(String code, String state) {
        UUID userId = tokenStore.getAndRemoveUserIdFromState(state)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired state token"));
        logger.info("handleCallback called for user {}", userId);

        // --- Step 1: Exchange authorization code for tokens ---
        // Spotify requires HTTP Basic auth with base64(clientId:clientSecret)
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(clientId, clientSecret);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("redirect_uri", redirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                tokenUrl, HttpMethod.POST, request, String.class
        );

        try {
            JsonNode json = objectMapper.readTree(response.getBody());
            String accessToken = json.get("access_token").asText();
            String refreshToken = json.has("refresh_token")
                    ? json.get("refresh_token").asText() : null;

            // --- Step 2: Save tokens to Redis ---
            if (refreshToken != null) {
                tokenStore.saveTokens(userId, accessToken, refreshToken);
            }

            // --- Step 3: Fetch top artists immediately ---
            callFetchTopArtists(userId, accessToken);

            // --- Step 4: Update MusicProfile with Spotify user ID ---
            // Fetch the Spotify user profile to get their Spotify ID
            HttpHeaders userHeaders = new HttpHeaders();
            userHeaders.setBearerAuth(accessToken);
            HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

            ResponseEntity<String> userResponse = restTemplate.exchange(
                    "https://api.spotify.com/v1/me", HttpMethod.GET, userRequest, String.class
            );
            JsonNode userJson = objectMapper.readTree(userResponse.getBody());
            String spotifyUserId = userJson.get("id").asText();

            MusicProfile profile = musicProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        MusicProfile mp = new MusicProfile();
                        mp.setUserId(userId);
                        return mp;
                    });
            profile.setSpotifyId(spotifyUserId);
            musicProfileRepository.save(profile);

            logger.info("Spotify linked successfully for user {}", userId);

        } catch (Exception e) {
            logger.error("Failed to handle Spotify callback for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Spotify OAuth callback failed", e);
        }
    }

    /**
     * Fetches the user's top 50 artists from Spotify and triggers vectorization.
     *
     * Spotify's /me/top/artists returns a JSON object with an "items" array.
     * Each item has: name (String), popularity (int), genres (List<String>).
     *
     * We compute play weights based on ranking position:
     *   Artist #1 gets weight 0.98, Artist #50 gets weight 0.02
     *   Formula: weight = (50 - position) / 50.0
     */
    public void callFetchTopArtists(UUID userId, String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        String url = topArtistsUrl + "?limit=50&time_range=medium_term";

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, String.class
            );

            JsonNode json = objectMapper.readTree(response.getBody());
            JsonNode items = json.get("items");

            List<String> artistNames = new ArrayList<>();
            if (items != null && items.isArray()) {
                for (JsonNode item : items) {
                    artistNames.add(item.get("name").asText());
                }
            }

            logger.info("Fetched {} artists from Spotify for user {}", artistNames.size(), userId);

            // Update MusicProfile with artist names
            MusicProfile profile = musicProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        MusicProfile mp = new MusicProfile();
                        mp.setUserId(userId);
                        return mp;
                    });
            profile.setTopArtistsJson(objectMapper.writeValueAsString(artistNames));
            profile.setLastSynced(LocalDateTime.now());

            // Vectorize immediately via gRPC (no Kafka dependency)
            try {
                List<Float> weights = new ArrayList<>();
                for (int i = 0; i < artistNames.size(); i++) {
                    weights.add((float)(artistNames.size() - i) / artistNames.size());
                }
                float[] vector = musicGrpcClient.vectorize(artistNames, weights);
                // Store vector as JSON array string
                List<Float> vectorList = new ArrayList<>();
                for (float v : vector) vectorList.add(v);
                profile.setMusicVectorJson(objectMapper.writeValueAsString(vectorList));
                logger.info("Vectorized music profile for user {} ({} artists → {}-dim vector)",
                        userId, artistNames.size(), vector.length);
            } catch (Exception ve) {
                logger.warn("gRPC vectorization failed, will retry via Kafka: {}", ve.getMessage());
            }

            musicProfileRepository.save(profile);

            // Also publish to Kafka as backup (for async re-vectorization)
            try {
                kafkaTemplate.send("music-refresh", userId.toString(), userId.toString());
                logger.info("Published music-refresh for user {}", userId);
            } catch (Exception ke) {
                logger.warn("Kafka publish failed (non-critical): {}", ke.getMessage());
            }

        } catch (Exception e) {
            logger.error("Failed to fetch top artists for user {}: {}", userId, e.getMessage());
        }
    }

    /**
     * Refreshes an expired access token using the stored refresh token.
     *
     * Spotify access tokens expire every hour. The refresh token lets us
     * get a new one without making the user log in again.
     */
    public String refreshAccessToken(UUID userId) {
        Optional<String> refreshTokenOpt = tokenStore.getRefreshToken(userId);
        if (refreshTokenOpt.isEmpty()) {
            throw new RuntimeException("No refresh token found for user " + userId);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(clientId, clientSecret);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", refreshTokenOpt.get());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    tokenUrl, HttpMethod.POST, request, String.class
            );

            JsonNode json = objectMapper.readTree(response.getBody());
            String newAccessToken = json.get("access_token").asText();

            // Save new access token (refresh token stays the same)
            tokenStore.saveTokens(userId, newAccessToken, refreshTokenOpt.get());

            return newAccessToken;
        } catch (Exception e) {
            logger.error("Failed to refresh token for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Token refresh failed", e);
        }
    }
}
