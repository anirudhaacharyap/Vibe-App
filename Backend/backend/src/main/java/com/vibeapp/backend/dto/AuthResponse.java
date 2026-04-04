package com.vibeapp.backend.dto;

/**
 * DTO returned after successful registration or login.
 *
 * Contains the JWT token the client must include in the
 * Authorization header for all subsequent requests:
 *   Authorization: Bearer <token>
 */
public class AuthResponse {

    private String token;
    private String email;
    private String name;

    public AuthResponse(String token, String email, String name) {
        this.token = token;
        this.email = email;
        this.name = name;
    }

    // --- Getters (setters not needed — constructed once) ---

    public String getToken() {
        return token;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }
}
