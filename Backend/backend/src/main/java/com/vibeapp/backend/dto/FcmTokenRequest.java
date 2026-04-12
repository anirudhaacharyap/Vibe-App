package com.vibeapp.backend.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * FcmTokenRequest — DTO for registering a device's FCM token.
 *
 * Flutter calls PUT /api/profile/fcm-token with this body
 * after the app starts and FirebaseMessaging generates a token.
 */
public class FcmTokenRequest {

    @NotBlank(message = "FCM token must not be blank")
    private String token;

    public FcmTokenRequest() {}

    public FcmTokenRequest(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
