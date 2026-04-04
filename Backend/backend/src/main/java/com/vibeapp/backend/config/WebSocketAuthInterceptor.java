package com.vibeapp.backend.config;

import com.vibeapp.backend.util.JwtUtil;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

/**
 * WebSocket Authentication Interceptor — Authenticates STOMP connections.
 *
 * WHY WEBSOCKET AUTH IS SEPARATE FROM REST AUTH:
 * REST requests go through Spring Security's filter chain
 * (JwtAuthFilter → SecurityConfig → Controller). WebSocket
 * connections do NOT. They go through a completely different
 * pipeline:
 *   WebSocket Handshake → STOMP CONNECT → Channel Interceptor
 *
 * So we need this interceptor to manually validate the JWT
 * on the STOMP CONNECT frame and set the authenticated user.
 *
 * HOW THE CLIENT AUTHENTICATES:
 * The Flutter/mobile app sends the JWT as a STOMP header
 * during the CONNECT frame:
 *
 *   CONNECT
 *   Authorization:Bearer eyJhbGciOi...
 *   accept-version:1.2
 *   heart-beat:0,0
 *
 * This interceptor reads that header, validates the JWT,
 * and sets the user as the Principal on the STOMP session.
 * All subsequent SEND/SUBSCRIBE frames from this connection
 * will have access to this Principal.
 */
@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public WebSocketAuthInterceptor(JwtUtil jwtUtil,
                                     UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Called BEFORE every message is sent through the inbound channel.
     *
     * We only care about CONNECT frames — that's when the client
     * establishes the WebSocket session and sends authentication.
     */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
            MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Extract the Authorization header from STOMP native headers
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                try {
                    // Extract email from JWT and load the user
                    String email = jwtUtil.extractEmail(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                    if (jwtUtil.isTokenValid(token, userDetails)) {
                        // Create an authentication token and set it as
                        // the Principal on this STOMP session.
                        // This makes the user available via
                        // @MessageMapping method's Principal parameter.
                        UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                            );
                        accessor.setUser(authToken);

                        // Also set in SecurityContext for this thread
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                } catch (Exception e) {
                    // JWT is invalid — don't authenticate.
                    // The connection will proceed without a Principal.
                    // If @MessageMapping methods require auth, they'll fail.
                }
            }
        }

        return message;
    }
}
