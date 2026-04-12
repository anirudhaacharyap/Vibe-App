package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.FcmTokenRequest;
import com.vibeapp.backend.dto.UpdateLocationRequest;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.UserRepository;
import com.vibeapp.backend.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Profile Controller — Handles user profile updates.
 *
 * PUT /api/profile/location  — Updates the user's GPS location.
 * PUT /api/profile/fcm-token — Registers the device's FCM token.
 *
 * All endpoints under /api/profile require a valid JWT token
 * (enforced by SecurityConfig's .anyRequest().authenticated()).
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;
    private final UserRepository userRepository;

    public ProfileController(ProfileService profileService,
                             UserRepository userRepository) {
        this.profileService = profileService;
        this.userRepository = userRepository;
    }

    /**
     * Update the current user's GPS location.
     *
     * HOW WE GET THE CURRENT USER:
     * The JwtAuthFilter already validated the JWT token and set
     * the Authentication object in the SecurityContext. We just
     * need to retrieve it. The principal is our User entity
     * (because User implements UserDetails).
     *
     * Request body example:
     *   { "latitude": 12.9352, "longitude": 77.6245 }
     *
     * Response example:
     *   { "message": "Location updated successfully" }
     */
    @PutMapping("/location")
    public ResponseEntity<Map<String, String>> updateLocation(
            @Valid @RequestBody UpdateLocationRequest request) {

        // Get the currently authenticated user from the security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        profileService.updateLocation(
            currentUser.getId(),
            request.getLatitude(),
            request.getLongitude()
        );

        return ResponseEntity.ok(Map.of("message", "Location updated successfully"));
    }

    /**
     * Register or update the device's FCM token for push notifications.
     *
     * Flutter calls this on app startup after FirebaseMessaging
     * generates a device token. Also called when the token rotates
     * (via FirebaseMessaging.instance.onTokenRefresh).
     *
     * Request body: { "token": "dXyz123..." }
     */
    @PutMapping("/fcm-token")
    public ResponseEntity<Map<String, String>> updateFcmToken(
            @Valid @RequestBody FcmTokenRequest request) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        currentUser.setFcmToken(request.getToken());
        userRepository.save(currentUser);

        return ResponseEntity.ok(Map.of("message", "FCM token updated successfully"));
    }
}
