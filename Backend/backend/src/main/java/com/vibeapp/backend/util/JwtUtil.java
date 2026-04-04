package com.vibeapp.backend.util;

import com.vibeapp.backend.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Utility — Generates and validates JSON Web Tokens.
 *
 * WHAT IS A JWT?
 * A JWT (JSON Web Token) is a compact, URL-safe string that contains
 * a set of "claims" (pieces of information) and a digital signature.
 *
 * Structure: HEADER.PAYLOAD.SIGNATURE
 *   - Header:    algorithm (HS256) + token type (JWT)
 *   - Payload:   claims like subject (email), issued-at, expiration
 *   - Signature: HMAC-SHA256 of header+payload using our secret key
 *
 * The signature ensures the token hasn't been tampered with.
 * If anyone changes the payload, the signature won't match,
 * and we reject the token.
 *
 * FLOW:
 *   1. User logs in with email + password → server returns a JWT
 *   2. Client stores the JWT (e.g., in mobile app secure storage)
 *   3. Client includes JWT in every request:
 *        Authorization: Bearer eyJhbGciOi...
 *   4. Server validates the JWT signature and extracts the email
 *   5. No database lookup needed to verify the session — the
 *      token IS the session (stateless authentication)
 */
@Component
public class JwtUtil {

    /**
     * The secret key used to sign tokens. Read from application.yml:
     *   app.jwt.secret: <your-long-random-string>
     *
     * This must be kept SECRET. Anyone with this key can forge
     * valid tokens. In production, use environment variables
     * or a secrets manager.
     */
    private final SecretKey signingKey;

    /**
     * How long a token is valid, in milliseconds.
     * 86400000 = 24 hours. After this, the client must log in again.
     */
    private final long expirationMs;

    public JwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        // Convert the secret string into an HMAC-SHA key.
        // The secret must be at least 256 bits (32 bytes) for HS256.
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Generate a new JWT for the given user.
     *
     * @param user the authenticated user
     * @return a signed JWT string
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(user.getEmail())    // who this token is for
                .issuedAt(now)               // when it was created
                .expiration(expiry)          // when it expires
                .signWith(signingKey)        // sign with our secret key
                .compact();                  // serialize to string
    }

    /**
     * Extract the email (subject claim) from a token.
     *
     * @param token the JWT string
     * @return the email address embedded in the token
     */
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Check if a token is valid for the given user.
     * Valid means: the email matches AND the token hasn't expired.
     *
     * @param token       the JWT string
     * @param userDetails the user to validate against
     * @return true if valid, false otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String email = extractEmail(token);
            return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            // Token is malformed, expired, or has an invalid signature.
            // We return false instead of throwing — the filter will
            // simply not authenticate the request.
            return false;
        }
    }

    // =========================================================
    // Private helpers
    // =========================================================

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)      // verify signature
                .build()
                .parseSignedClaims(token)    // parse and validate
                .getPayload();               // extract claims
    }

    private boolean isTokenExpired(String token) {
        Date expiration = extractAllClaims(token).getExpiration();
        return expiration.before(new Date());
    }
}
