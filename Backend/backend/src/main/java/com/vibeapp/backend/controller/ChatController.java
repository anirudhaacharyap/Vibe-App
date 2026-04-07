package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.ChatMessage;
import com.vibeapp.backend.dto.MessageDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Chat REST Controller — Serves chat history AND sends messages via HTTP.
 *
 * TWO WAYS TO SEND MESSAGES:
 *   1. WebSocket (real-time): STOMP SEND to /app/chat/{matchId}
 *   2. REST (fallback):       POST /api/chat/{matchId}/send
 *
 * Both go through ChatService.sendMessage(), which saves to DB
 * AND broadcasts to WebSocket subscribers. So even messages
 * sent via REST will appear live for WebSocket subscribers.
 *
 * WHY HAVE A REST FALLBACK?
 *   - Easier to test (Postman can't easily do STOMP)
 *   - Fallback for unreliable mobile connections
 *   - Some corporate networks block WebSocket
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Get chat history for a match.
     *
     * Example request:
     *   GET /api/chat/{matchId}/history
     *   Authorization: Bearer TOKEN_A
     */
    @GetMapping("/{matchId}/history")
    public ResponseEntity<List<MessageDto>> getChatHistory(
            @PathVariable UUID matchId) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        List<MessageDto> messages = chatService.getChatHistory(
            matchId, currentUser.getId()
        );

        return ResponseEntity.ok(messages);
    }

    /**
     * Send a chat message via REST (alternative to WebSocket).
     *
     * This calls the SAME ChatService.sendMessage() method as
     * the WebSocket handler, so the message is:
     *   1. Saved to the database
     *   2. Broadcast to WebSocket subscribers on /topic/chat/{matchId}
     *
     * Example request:
     *   POST /api/chat/{matchId}/send
     *   Authorization: Bearer TOKEN_A
     *   Body: { "content": "Hey! We matched!" }
     *
     * Example response:
     *   {
     *     "matchId": "uuid",
     *     "senderId": "uuid",
     *     "senderName": "Anirudha",
     *     "content": "Hey! We matched!",
     *     "sentAt": "2026-04-04T08:45:00"
     *   }
     */
    @PostMapping("/{matchId}/send")
    public ResponseEntity<ChatMessage> sendMessage(
            @PathVariable UUID matchId,
            @RequestBody Map<String, String> body) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        String content = body.get("content");
        if (content == null || content.isBlank()) {
            throw new RuntimeException("Message content is required");
        }

        ChatMessage chatMessage = chatService.sendMessage(
            currentUser.getId(), matchId, content
        );

        return ResponseEntity.ok(chatMessage);
    }
}
