package com.vibeapp.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.locationtech.jts.geom.Point;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

/**
 * User Entity — The core identity in Vibe App.
 *
 * HOW JPA ENTITIES WORK:
 * - @Entity tells Hibernate: "this class maps to a database table."
 * - Each field becomes a column (unless marked @Transient).
 * - Hibernate reads this class at startup and creates/updates
 *   the "users" table automatically (because ddl-auto = update).
 *
 * WHY IMPLEMENT UserDetails?
 * Spring Security needs a UserDetails object to represent the
 * currently authenticated user. By implementing this interface
 * directly on our entity, we avoid creating a separate wrapper
 * class. The User entity IS the security principal.
 */
@Entity
@Table(name = "users")
public class User implements UserDetails {

    /**
     * UUID primary key — better than auto-increment integers for:
     *   1. Security: users can't guess other user IDs by incrementing
     *   2. Distributed systems: no central counter needed
     *   3. Privacy: doesn't reveal how many users you have
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Display name shown in the app. Cannot be null.
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * User's age. Cannot be null. Used for filtering in discovery.
     */
    @Column(name = "age", nullable = false)
    private Integer age;

    /**
     * Optional bio / about text. Shown on the user's profile card.
     */
    @Column(name = "bio")
    private String bio;

    /**
     * Email address — used as the login identifier.
     * Must be unique across all users. Cannot be null.
     */
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    /**
     * BCrypt-hashed password. NEVER store plain text passwords.
     * The raw password is hashed in AuthService before saving.
     */
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * What the user is looking for: "dating", "friends", or "both".
     * Used to match users with compatible intents.
     */
    @Column(name = "intent", nullable = false)
    private String intent;

    /**
     * Firebase Cloud Messaging token for push notifications.
     * Nullable because it's set later when the mobile app
     * registers for push notifications.
     */
    @Column(name = "fcm_token")
    private String fcmToken;

    /**
     * GPS location stored as a PostGIS geometry Point.
     *
     * SRID 4326 = WGS84 — the coordinate system used by GPS
     * satellites and every smartphone on Earth. Coordinates are
     * stored as (longitude, latitude) in the database.
     *
     * Nullable because users don't have a location until they
     * explicitly share it from the mobile app.
     *
     * The columnDefinition tells PostgreSQL to create this column
     * as a PostGIS geometry type that only accepts 2D Points
     * in the WGS84 coordinate system.
     */
    @Column(columnDefinition = "geometry(Point,4326)")
    private Point location;

    /**
     * Timestamp of when this account was created.
     * Auto-set by @PrePersist — you never set this manually.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * @PrePersist runs automatically BEFORE Hibernate inserts
     * a new row. We use it to set createdAt to "right now"
     * without requiring the caller to set it.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // =========================================================
    // UserDetails implementation
    // =========================================================
    // These methods are required by Spring Security's UserDetails
    // interface. They tell Spring Security:
    //   - What username to use (we use email)
    //   - What password to check
    //   - What roles/authorities the user has
    //   - Whether the account is active

    /**
     * Spring Security uses this as the "username" for authentication.
     * We use the email address as the login identifier.
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Returns the hashed password for Spring Security to verify
     * against the provided credentials.
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Returns the user's granted authorities (roles/permissions).
     * For now we return an empty list — no role-based access yet.
     * Later we can add roles like ROLE_USER, ROLE_ADMIN, etc.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    /**
     * All four "isXxx" methods return true because we don't
     * have account locking, expiration, or disabling features yet.
     * In production, you'd tie these to real database flags.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    // =========================================================
    // Getters and Setters
    // =========================================================

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Point getLocation() {
        return location;
    }

    public void setLocation(Point location) {
        this.location = location;
    }
}
