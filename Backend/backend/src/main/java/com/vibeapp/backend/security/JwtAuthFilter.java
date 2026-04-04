package com.vibeapp.backend.security;

import com.vibeapp.backend.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter — runs on EVERY HTTP request.
 *
 * HOW SPRING SECURITY FILTERS WORK:
 * Spring Security is a chain of filters that run before your
 * controller code. Each filter can inspect, modify, or reject
 * the request. Our JwtAuthFilter plugs into this chain.
 *
 * OncePerRequestFilter guarantees this filter runs exactly ONCE
 * per request (even if the request is forwarded internally).
 *
 * WHAT THIS FILTER DOES:
 * 1. Reads the "Authorization" header from the HTTP request
 * 2. If the header is "Bearer <token>", extracts the token
 * 3. Extracts the email from the token using JwtUtil
 * 4. Loads the full User from the database
 * 5. Validates the token (signature + expiration)
 * 6. If valid, tells Spring Security "this user is authenticated"
 *    by setting the SecurityContext
 * 7. If invalid or missing, does nothing — the request continues
 *    unauthenticated (Spring Security will block it later if
 *    the endpoint requires authentication)
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Get the Authorization header
        final String authHeader = request.getHeader("Authorization");

        // 2. If no header or doesn't start with "Bearer ", skip this filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the token (everything after "Bearer ")
        final String token = authHeader.substring(7);

        try {
            // 4. Extract the email from the token's subject claim
            final String email = jwtUtil.extractEmail(token);

            // 5. Only proceed if we got an email AND there's no
            //    authentication already set (avoid double-processing)
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Load the full user from the database
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // 7. Validate: does the token's email match the user,
                //    and is the token not expired?
                if (jwtUtil.isTokenValid(token, userDetails)) {

                    // 8. Create an authentication token and set it
                    //    in the SecurityContext. This tells Spring:
                    //    "this request is authenticated as this user."
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,          // the principal (who)
                                    null,                 // credentials (null — we already verified)
                                    userDetails.getAuthorities()  // granted authorities
                            );

                    // Attach request details (IP address, session, etc.)
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // Set the authentication in the SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token is malformed, expired, or has a bad signature.
            // We do NOT throw an exception — we just don't authenticate.
            // Spring Security will handle the 401/403 response
            // if the endpoint requires authentication.
            logger.debug("JWT authentication failed: " + e.getMessage());
        }

        // 9. Continue the filter chain regardless of auth result
        filterChain.doFilter(request, response);
    }
}
