package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.MessageDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Chat REST Controller — Serves chat history via HTTP.
 *
 * WHY DO WE NEED REST WHEN WE HAVE WEBSOCKET?
 * When a user opens a chat screen, the flow is:
 *   1. FIRST: Load previous messages via REST (this endpoint)
 *   2. THEN: Subscribe to WebSocket for live updates
 *
 * You can't use WebSocket to fetch history because:
 *   - WebSocket is push-based (server → client)
 *   - The client needs to request specific data (pull-based)
 *   - REST is better for request-response patterns
 *
 * This "REST for history + WebSocket for live" pattern is
 * used by almost every chat app (WhatsApp, Slack, Discord).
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
     *
     * Example response:
     * [
     *   {
     *     "id": "uuid",
     *     "matchId": "uuid",
     *     "senderId": "uuid",
     *     "senderName": "Anirudha",
     *     "content": "Hey! We matched!",
     *     "sentAt": "2026-04-04T08:15:00"
     *   }
     * ]
     */
    @GetMapping("/{matchId}/history")
    public ResponseEntity<List<MessageDto>> getChatHistory(
            @PathVariable UUID matchId) {

        // Get the currently authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        List<MessageDto> messages = chatService.getChatHistory(
            matchId, currentUser.getId()
        );

        return ResponseEntity.ok(messages);
    }
}
