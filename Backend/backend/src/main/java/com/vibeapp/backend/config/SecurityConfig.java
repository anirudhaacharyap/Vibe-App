package com.vibeapp.backend.config;

import com.vibeapp.backend.security.JwtAuthFilter;
import com.vibeapp.backend.security.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration — JWT Authentication
 * =============================================
 * This replaces the "wide open" dev config. Now:
 *   - /api/auth/register and /api/auth/login are PUBLIC
 *   - /health is PUBLIC (for monitoring)
 *   - ALL other endpoints require a valid JWT token
 *
 * HOW IT ALL FITS TOGETHER:
 *   1. Client POSTs to /api/auth/login with email + password
 *   2. AuthController validates credentials and returns a JWT
 *   3. Client includes JWT in subsequent requests:
 *        Authorization: Bearer eyJhbGciOi...
 *   4. JwtAuthFilter intercepts the request, validates the token,
 *      and sets the authentication context
 *   5. Spring Security sees the request is authenticated and
 *      allows it through to the controller
 *
 * FILTER CHAIN ORDER:
 *   Request → JwtAuthFilter → UsernamePasswordAuthFilter → ... → Controller
 *   We insert our JwtAuthFilter BEFORE Spring's default
 *   UsernamePasswordAuthenticationFilter.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          UserDetailsServiceImpl userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    /**
     * The main security filter chain — defines which endpoints
     * are public and which require authentication.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for stateless REST APIs.
            // CSRF protection is for browser-based form submissions.
            // Mobile apps use JWT tokens instead.
            .csrf(AbstractHttpConfigurer::disable)

            // Define authorization rules for each endpoint
            .authorizeHttpRequests(auth -> auth
                // PUBLIC endpoints — no token required
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/health",
                    "/actuator/**",  // Prometheus metrics scraper — no JWT needed
                    "/error",   // Spring's error page — must be public so
                                // server errors show as 500 (with details)
                                // instead of being masked as 403 Forbidden.
                    "/ws/**",   // WebSocket handshake endpoint.
                                // Auth happens via STOMP interceptor, not
                                // the HTTP security filter chain.
                    "/graphiql/**", // Browser-based GraphQL IDE
                    "/api/music/callback" // Spotify OAuth callback — called by
                                         // Spotify's redirect, no JWT involved.
                ).permitAll()

                // EVERYTHING ELSE requires a valid JWT
                .anyRequest().authenticated()
            )

            // STATELESS sessions — no server-side session storage.
            // Each request must carry its own JWT token.
            // This is essential for REST APIs and mobile backends.
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Disable Spring's default login page and HTTP Basic popup.
            // We handle auth through our own /api/auth endpoints.
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)

            // Insert our JWT filter BEFORE Spring's default auth filter.
            // This ensures JWT tokens are checked on every request
            // before Spring tries its own username/password auth.
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Password encoder — BCrypt with strength 10 (default).
     *
     * BCrypt is a one-way hash function designed for passwords:
     *   - Automatically generates a random salt
     *   - Intentionally slow (prevents brute-force attacks)
     *   - Same password produces DIFFERENT hashes each time
     *     (because of the random salt)
     *
     * Usage:
     *   encode("mypassword")  → "$2a$10$N9qo8u..."  (hash)
     *   matches("mypassword", hash) → true
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication Manager — wires together the UserDetailsService
     * and the PasswordEncoder so Spring Security knows HOW to
     * verify credentials.
     *
     * Flow when AuthService calls authenticationManager.authenticate():
     *   1. DaoAuthenticationProvider calls userDetailsService
     *      to load the user from the database
     *   2. It then uses passwordEncoder to compare the raw
     *      password with the stored BCrypt hash
     *   3. If they match → authentication succeeds
     *   4. If not → BadCredentialsException
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    /**
     * WebSocket Security Bypass — Let WebSocket requests skip
     * the entire Spring Security filter chain.
     *
     * WHY THIS IS NEEDED:
     * WebSocket handshakes are HTTP requests (GET with Upgrade header).
     * Without this, Spring Security intercepts the handshake and
     * blocks it because there's no JWT in the HTTP request.
     *
     * WebSocket auth happens at the STOMP layer instead, using our
     * WebSocketAuthInterceptor which reads the JWT from the STOMP
     * CONNECT frame's native headers.
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.ignoring().requestMatchers("/ws/**");
    }
}
