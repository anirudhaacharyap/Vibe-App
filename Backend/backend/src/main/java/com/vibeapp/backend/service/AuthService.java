package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.AuthResponse;
import com.vibeapp.backend.dto.LoginRequest;
import com.vibeapp.backend.dto.RegisterRequest;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.UserRepository;
import com.vibeapp.backend.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authentication Service — Business logic for register and login.
 *
 * WHY A SEPARATE SERVICE LAYER?
 * Controllers should only handle HTTP concerns (parsing requests,
 * forming responses). Business logic belongs in a @Service class.
 *
 * This separation makes the code:
 *   1. Testable — you can unit test AuthService without HTTP
 *   2. Reusable — other services can call register/login too
 *   3. Clean — controllers stay thin and focused
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Register a new user.
     *
     * FLOW:
     * 1. Check if the email is already taken
     * 2. Create a new User entity
     * 3. Hash the password with BCrypt BEFORE saving
     * 4. Save to PostgreSQL
     * 5. Generate a JWT so the user is immediately logged in
     * 6. Return the JWT + user info
     *
     * @param request the registration form data
     * @return JWT token + user info
     * @throws RuntimeException if email is already registered
     */
    public AuthResponse register(RegisterRequest request) {
        // Check for existing email
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Build the User entity
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setAge(request.getAge());
        user.setIntent(request.getIntent());

        // CRITICAL: Hash the password before storing!
        // NEVER store plain text passwords in the database.
        // BCrypt produces a different hash each time (random salt),
        // so even identical passwords have different hashes.
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Save to database — Hibernate generates the UUID and
        // @PrePersist sets createdAt automatically
        userRepository.save(user);

        // Generate a JWT token for the new user
        String token = jwtUtil.generateToken(user);

        return new AuthResponse(token, user.getEmail(), user.getName());
    }

    /**
     * Log in an existing user.
     *
     * FLOW:
     * 1. Find the user by email
     * 2. Verify the password against the stored BCrypt hash
     * 3. Generate a new JWT
     * 4. Return the JWT + user info
     *
     * @param request the login credentials
     * @return JWT token + user info
     * @throws RuntimeException if user not found or wrong password
     */
    public AuthResponse login(LoginRequest request) {
        // Find the user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify the password.
        // passwordEncoder.matches() takes the RAW password and
        // the stored HASH, and returns true if they match.
        //
        // COMMON BUG: Do NOT call encode() on the input password
        // and then compare hashes! BCrypt uses random salts, so
        // encoding the same password twice gives DIFFERENT hashes.
        // Always use matches().
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Generate a new JWT for this login session
        String token = jwtUtil.generateToken(user);

        return new AuthResponse(token, user.getEmail(), user.getName());
    }
}
