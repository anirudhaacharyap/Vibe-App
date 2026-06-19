package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.AuthResponse;
import com.vibeapp.backend.dto.LoginRequest;
import com.vibeapp.backend.dto.RegisterRequest;
import com.vibeapp.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * Authentication Controller — HTTP endpoints for register and login.
 *
 * ENDPOINTS:
 *   POST /api/auth/register  → Create a new account, get a JWT
 *   POST /api/auth/login     → Log in, get a JWT
 *
 * Both endpoints are PUBLIC (see SecurityConfig — they're in the
 * permitAll() list). No Authorization header needed.
 *
 * AFTER GETTING A TOKEN:
 * Include it in all subsequent requests:
 *   Authorization: Bearer eyJhbGciOi...
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user account.
     *
     * @param request the registration data (validated with @Valid)
     * @return 200 OK with JWT token + user info, or 400 if invalid
     *
     * EXAMPLE REQUEST:
     *   POST /api/auth/register
     *   Content-Type: application/json
     *   {
     *     "name": "Anirudh",
     *     "email": "anirudh@vibeapp.com",
     *     "password": "secure123",
     *     "age": 21,
     *     "intent": "friends"
     *   }
     *
     * EXAMPLE RESPONSE (200 OK):
     *   {
     *     "token": "eyJhbGciOi...",
     *     "email": "anirudh@vibeapp.com",
     *     "name": "Anirudh"
     *   }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Return 400 Bad Request with the error message.
            // e.g., "Email already registered"
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage() != null ? e.getMessage() : "An unexpected error occurred"));
        }
    }

    /**
     * Log in with existing credentials.
     *
     * @param request email and password
     * @return 200 OK with JWT token, or 400 if credentials are wrong
     *
     * EXAMPLE REQUEST:
     *   POST /api/auth/login
     *   Content-Type: application/json
     *   {
     *     "email": "anirudh@vibeapp.com",
     *     "password": "secure123"
     *   }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage() != null ? e.getMessage() : "An unexpected error occurred"));
        }
    }
}
