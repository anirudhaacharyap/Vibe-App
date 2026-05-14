package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.ChatMessage;
import com.vibeapp.backend.dto.MessageDto;
import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.Message;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.MessageRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Chat Service — Handles sending and retrieving chat messages.
 *
 * This service does TWO things:
 *   1. sendMessage: saves to DB, then broadcasts via WebSocket
 *   2. getChatHistory: loads previous messages from DB (REST)
 *
 * SimpMessagingTemplate is Spring's tool for pushing messages
 * to WebSocket subscribers. "Simp" stands for "Simple Messaging
 * Protocol" — it's the server-side API for STOMP.
 *
 * convertAndSend("/topic/chat/{matchId}", chatMessage):
 *   - Converts the ChatMessage to JSON using Jackson
 *   - Sends it to all clients subscribed to that destination
 *   - The client receives it as a STOMP MESSAGE frame
 */
@Service
public class ChatService {

    private final MessageRepository messageRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    public ChatService(MessageRepository messageRepository,
                       MatchRepository matchRepository,
                       UserRepository userRepository,
                       SimpMessagingTemplate messagingTemplate,
                       NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.notificationService = notificationService;
    }

    /**
     * Send a chat message.
     *
     * Flow:
     *   1. Verify match exists and sender is a member
     *   2. Save the message to the database
     *   3. Build a ChatMessage DTO with sender name and timestamp
     *   4. Broadcast to /topic/chat/{matchId}
     *   5. Return the DTO (for the REST fallback path)
     *
     * @param senderId UUID of the message sender
     * @param matchId  UUID of the match (conversation)
     * @param content  The message text
     * @return ChatMessage DTO with all fields populated
     */
    @Transactional
    public ChatMessage sendMessage(UUID senderId, UUID matchId, String content) {

        // 1. Verify match exists
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));

        // 2. Verify sender is part of this match
        //    (prevents users from sending messages to matches
        //     they're not part of)
        boolean isMember = match.getUserAId().equals(senderId)
            || match.getUserBId().equals(senderId);
        if (!isMember) {
            throw new RuntimeException("Not a member of this match");
        }

        // 3. Fetch sender's name for the broadcast
        User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new RuntimeException("Sender not found"));

        // 4. Save the message to the database
        Message message = new Message();
        message.setMatchId(matchId);
        message.setSenderId(senderId);
        message.setContent(content);
        messageRepository.save(message);

        // 5. Build the ChatMessage DTO
        LocalDateTime sentAt = message.getSentAt();
        ChatMessage chatMessage = new ChatMessage(
            matchId, senderId, sender.getName(), content, sentAt
        );

        // 6. Broadcast to all subscribers of this chat topic
        //    Anyone subscribed to /topic/chat/{matchId} will
        //    receive this message instantly via WebSocket
        messagingTemplate.convertAndSend(
            "/topic/chat/" + matchId, chatMessage
        );

        // 7. Send offline push notification to the OTHER user
        //    In production, only send if recipient is offline.
        //    For now, send always — Flutter handles duplicates.
        UUID recipientId = match.getUserAId().equals(senderId)
                ? match.getUserBId()
                : match.getUserAId();
        notificationService.sendNotification(
                recipientId,
                NotificationPayloads.newMessageTitle(sender.getName()),
                NotificationPayloads.newMessageBody(content),
                NotificationPayloads.newMessageData(
                        matchId.toString(), sender.getName()));

        return chatMessage;
    }

    /**
     * Get chat history for a match (REST endpoint).
     *
     * Called when the mobile app opens a chat screen —
     * loads all previous messages before subscribing
     * to live updates via WebSocket.
     *
     * @param matchId     UUID of the match
     * @param requesterId UUID of the user requesting history
     * @return List of MessageDto in chronological order
     */
    public List<MessageDto> getChatHistory(UUID matchId, UUID requesterId) {

        // Verify requester is a member of this match
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));

        boolean isMember = match.getUserAId().equals(requesterId)
            || match.getUserBId().equals(requesterId);
        if (!isMember) {
            throw new RuntimeException("Not a member of this match");
        }

        // Fetch all messages in chronological order
        List<Message> messages = messageRepository.findByMatchIdOrderBySentAtAsc(matchId);

        // Map each Message to MessageDto (include sender name)
        List<MessageDto> messageDtos = new ArrayList<>();

        // ⚡ Bolt: Fix N+1 query problem by batch fetching senders
        // 1. Extract all sender IDs
        Set<UUID> senderIds = messages.stream()
                .map(Message::getSenderId)
                .collect(Collectors.toSet());

        if (!senderIds.isEmpty()) {
            // 2. Batch fetch all senders
            List<User> senders = userRepository.findAllById(senderIds);

            // 3. Map for O(1) memory lookup
            Map<UUID, User> senderMap = senders.stream()
                    .collect(Collectors.toMap(User::getId, u -> u));

            for (Message msg : messages) {
                User sender = senderMap.get(msg.getSenderId());
                String senderName = sender != null ? sender.getName() : "Unknown";
                messageDtos.add(MessageDto.from(msg, senderName));
            }
        }

        return messageDtos;
    }
}
