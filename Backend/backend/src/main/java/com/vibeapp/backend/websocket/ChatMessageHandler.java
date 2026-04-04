package com.vibeapp.backend.websocket;

import com.vibeapp.backend.dto.ChatMessage;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.ChatService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

/**
 * WebSocket Chat Handler — Receives messages via STOMP.
 *
 * THIS IS A @Controller, NOT @RestController!
 * WebSocket message handlers use @Controller because they
 * don't return HTTP responses — they process STOMP messages.
 *
 * @MessageMapping vs @RequestMapping:
 *   - @RequestMapping maps HTTP requests  → GET /api/chat/...
 *   - @MessageMapping maps STOMP messages → /app/chat/...
 *
 *   The "/app" prefix is added AUTOMATICALLY from
 *   WebSocketConfig.setApplicationDestinationPrefixes("/app").
 *   So @MessageMapping("/chat/{matchId}") handles messages
 *   sent to "/app/chat/{matchId}".
 *
 * HOW PRINCIPAL WORKS IN WEBSOCKET:
 * In REST controllers, you get the current user from
 * SecurityContextHolder. In WebSocket handlers, the user is
 * available as a Principal parameter — it was set by our
 * WebSocketAuthInterceptor during the STOMP CONNECT frame.
 *
 * The Principal is actually a UsernamePasswordAuthenticationToken
 * wrapping our User entity (UserDetails). We cast to get the user.
 */
@Controller
public class ChatMessageHandler {

    private final ChatService chatService;

    public ChatMessageHandler(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Handle incoming chat messages.
     *
     * Client sends:
     *   SEND
     *   destination:/app/chat/{matchId}
     *   content-type:application/json
     *
     *   {"content":"Hey! We matched!"}
     *
     * This method:
     *   1. Extracts the sender from the Principal
     *   2. Calls ChatService to save and broadcast
     *   3. No return value — broadcasting is done by ChatService
     *      using SimpMessagingTemplate
     *
     * @param matchId     The match UUID from the destination path
     * @param chatMessage The JSON payload (deserialized by Jackson)
     * @param principal   The authenticated user (set during CONNECT)
     */
    @MessageMapping("/chat/{matchId}")
    public void handleChatMessage(
            @DestinationVariable UUID matchId,
            ChatMessage chatMessage,
            Principal principal) {

        // Extract the User from the Principal.
        // The Principal is a UsernamePasswordAuthenticationToken
        // whose "principal" field is our User entity.
        UsernamePasswordAuthenticationToken authToken =
            (UsernamePasswordAuthenticationToken) principal;
        User sender = (User) authToken.getPrincipal();

        // Process the message: save to DB + broadcast to subscribers
        chatService.sendMessage(
            sender.getId(),
            matchId,
            chatMessage.getContent()
        );
    }
}
