package com.vibeapp.backend.controller;

import com.vibeapp.backend.model.MusicProfile;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.MusicProfileRepository;
import com.vibeapp.backend.repository.UserRepository;
import com.vibeapp.backend.service.SpotifyOAuthService;
import com.vibeapp.backend.service.SpotifyTokenStore;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * MusicController — Endpoints for Spotify OAuth and music profile.
 *
 * IMPORTANT: /api/music/callback must be PUBLIC (no JWT) because
 * Spotify redirects the browser there — Spotify doesn't know our JWT.
 */
@RestController
@RequestMapping("/api/music")
public class MusicController {

    private final SpotifyOAuthService spotifyOAuthService;
    private final MusicProfileRepository musicProfileRepository;
    private final SpotifyTokenStore tokenStore;
    private final UserRepository userRepository;

    public MusicController(SpotifyOAuthService spotifyOAuthService,
                           MusicProfileRepository musicProfileRepository,
                           SpotifyTokenStore tokenStore,
                           UserRepository userRepository) {
        this.spotifyOAuthService = spotifyOAuthService;
        this.musicProfileRepository = musicProfileRepository;
        this.tokenStore = tokenStore;
        this.userRepository = userRepository;
    }

    /**
     * Step 1 of OAuth: Returns the Spotify authorization URL.
     * Flutter opens this URL in a browser/webview.
     */
    @GetMapping("/link")
    public ResponseEntity<?> getSpotifyLink() {
        UUID userId = getCurrentUserId();
        String authorizationUrl = spotifyOAuthService.buildAuthorizationUrl(userId);
        return ResponseEntity.ok(Map.of("authUrl", authorizationUrl));
    }

    /**
     * Step 2 of OAuth: Spotify redirects the browser here with code + state.
     *
     * This endpoint is PUBLIC — Spotify calls it directly, no JWT involved.
     * Shows a simple HTML confirmation page that the user can close.
     */
    @GetMapping("/callback")
    public ResponseEntity<String> spotifyCallback(@RequestParam String code,
                                                   @RequestParam String state) {
        spotifyOAuthService.handleCallback(code, state);

        String html = """
                <html>
                <body style="background:#1a1a2e;color:#e0e0e0;font-family:sans-serif;
                             display:flex;justify-content:center;align-items:center;
                             height:100vh;margin:0;">
                    <div style="text-align:center;">
                        <h1 style="color:#1DB954;">✓ Spotify Connected!</h1>
                        <p>You can close this tab and return to the app.</p>
                    </div>
                </body>
                </html>
                """;

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    /**
     * Check if the user has linked their Spotify account.
     */
    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        UUID userId = getCurrentUserId();
        Optional<MusicProfile> profileOpt = musicProfileRepository.findByUserId(userId);

        if (profileOpt.isEmpty() || profileOpt.get().getSpotifyId() == null) {
            return ResponseEntity.ok(Map.of(
                    "spotifyLinked", false,
                    "artistCount", 0
            ));
        }

        MusicProfile profile = profileOpt.get();
        int artistCount = 0;
        if (profile.getTopArtistsJson() != null) {
            // Count commas + 1 gives a rough artist count from JSON array
            artistCount = profile.getTopArtistsJson().split(",").length;
        }

        return ResponseEntity.ok(Map.of(
                "spotifyLinked", true,
                "lastSynced", profile.getLastSynced() != null
                        ? profile.getLastSynced().toString() : "never",
                "artistCount", artistCount
        ));
    }

    /**
     * Manually re-fetch the user's latest Spotify data.
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshMusic() {
        UUID userId = getCurrentUserId();

        // Try to get existing access token, refresh if expired
        Optional<String> accessTokenOpt = tokenStore.getAccessToken(userId);
        String accessToken;
        if (accessTokenOpt.isPresent()) {
            accessToken = accessTokenOpt.get();
        } else {
            accessToken = spotifyOAuthService.refreshAccessToken(userId);
        }

        spotifyOAuthService.callFetchTopArtists(userId, accessToken);
        return ResponseEntity.ok(Map.of("message", "Music profile refreshed"));
    }

    /**
     * Extract the current user's UUID from the JWT security context.
     */
    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
