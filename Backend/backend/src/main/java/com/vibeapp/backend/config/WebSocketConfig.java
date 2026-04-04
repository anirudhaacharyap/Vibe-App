package com.vibeapp.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket Configuration — Enables STOMP messaging.
 *
 * ======================================================
 * WHAT IS WEBSOCKET vs HTTP?
 * ======================================================
 * Regular HTTP is request-response:
 *   Client: "Give me data" → Server: "Here's data" → Connection closes
 *   Client must ask again if it wants updates.
 *
 * WebSocket is a PERSISTENT connection:
 *   Client connects once → connection stays open → Server can push
 *   messages to the client at ANY time without the client asking.
 *
 * This is perfect for chat, because when User A sends a message,
 * the server needs to PUSH that message to User B instantly —
 * User B didn't make a request asking for it.
 *
 * ======================================================
 * WHAT IS STOMP?
 * ======================================================
 * Raw WebSocket gives you a persistent connection, but it's
 * just a "pipe" — you send bytes and receive bytes. You'd
 * have to build your own routing, subscriptions, and message
 * format from scratch.
 *
 * STOMP (Simple Text Oriented Messaging Protocol) is a protocol
 * that runs ON TOP of WebSocket and gives you:
 *   - Destinations: like URLs for messages (/topic/chat/123)
 *   - Subscriptions: clients can subscribe to receive messages
 *     from specific destinations
 *   - Message routing: Spring automatically routes messages to
 *     the right subscribers
 *   - Content types: built-in JSON support
 *
 * Think of it like this:
 *   WebSocket = the highway (raw transport)
 *   STOMP = the traffic rules (routing, lanes, signs)
 *
 * ======================================================
 * THE THREE CONCEPTS YOU NEED TO KNOW
 * ======================================================
 * 1. /app prefix — Messages SENT by the client TO the server.
 *    The client sends to "/app/chat/{matchId}" and Spring
 *    routes it to a @MessageMapping handler.
 *
 * 2. /topic prefix — Channels the client SUBSCRIBES to.
 *    When the server broadcasts to "/topic/chat/{matchId}",
 *    all subscribed clients receive the message.
 *
 * 3. SimpMessagingTemplate — The server-side tool for pushing
 *    messages. Called like:
 *    messagingTemplate.convertAndSend("/topic/chat/123", message)
 *
 * ======================================================
 * CHAT FLOW
 * ======================================================
 * 1. Both users subscribe to /topic/chat/{matchId}
 * 2. User A sends a message to /app/chat/{matchId}
 * 3. Spring routes it to the @MessageMapping("/chat/{matchId}") handler
 * 4. Handler saves to DB, then broadcasts to /topic/chat/{matchId}
 * 5. User B (subscribed) receives the message instantly
 *
 * ======================================================
 * WHAT IS SockJS FALLBACK?
 * ======================================================
 * Not all environments support WebSocket (corporate proxies,
 * old browsers, some mobile networks). SockJS automatically
 * falls back to HTTP long-polling if WebSocket fails.
 * The client code stays the same — SockJS handles the switch
 * transparently. It's insurance for spotty connections.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthInterceptor webSocketAuthInterceptor;

    public WebSocketConfig(WebSocketAuthInterceptor webSocketAuthInterceptor) {
        this.webSocketAuthInterceptor = webSocketAuthInterceptor;
    }

    /**
     * Configure the message broker (the thing that routes messages).
     *
     * enableSimpleBroker("/topic"):
     *   Turns on an in-memory message broker that handles
     *   destinations starting with "/topic". When the server
     *   sends to "/topic/chat/123", the broker finds all clients
     *   subscribed to that destination and delivers the message.
     *
     * setApplicationDestinationPrefixes("/app"):
     *   Messages starting with "/app" go to @MessageMapping methods.
     *   So /app/chat/{matchId} → @MessageMapping("/chat/{matchId}")
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Register the WebSocket endpoint that clients connect to.
     *
     * addEndpoint("/ws"):
     *   Clients connect to ws://localhost:8090/ws to establish
     *   the WebSocket connection. This is the "handshake" URL.
     *
     * setAllowedOriginPatterns("*"):
     *   Allow connections from any origin. In production, you'd
     *   restrict this to your mobile app's domain.
     *
     * withSockJS():
     *   Enables SockJS fallback. The actual WebSocket URL becomes
     *   ws://localhost:8090/ws/websocket (SockJS adds the suffix).
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
            .setAllowedOriginPatterns("*")
            .withSockJS();
    }

    /**
     * Register our JWT auth interceptor on the inbound channel.
     *
     * The inbound channel is where ALL messages from clients arrive
     * (CONNECT, SUBSCRIBE, SEND, etc.). Our interceptor checks the
     * JWT token on the CONNECT frame and sets the authenticated user.
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(webSocketAuthInterceptor);
    }
}
