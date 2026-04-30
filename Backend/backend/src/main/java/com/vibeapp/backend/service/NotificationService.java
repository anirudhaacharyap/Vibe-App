package com.vibeapp.backend.service;

import com.google.firebase.messaging.*;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * NotificationService — Sends real FCM push notifications via Firebase HTTP v1 API.
 *
 * WHAT IS FCM?
 * Firebase Cloud Messaging is Google's free push notification service.
 * Instead of your server connecting directly to every phone (impossible
 * because phones are behind NAT/firewalls), you send the notification to
 * Google's FCM servers, which handle delivery to the device.
 *
 * Flow: Spring Boot → FCM servers → Android/iOS device
 *
 * NOTIFICATION vs DATA PAYLOAD:
 * Each FCM message has two parts:
 *   1. Notification: visible title + body — the OS displays this automatically
 *   2. Data: invisible key-value pairs — Flutter reads these silently to
 *      know which screen to navigate to when the user taps the notification
 */
@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final UserRepository userRepository;
    private final VibeMetrics vibeMetrics;

    public NotificationService(UserRepository userRepository,
                               VibeMetrics vibeMetrics) {
        this.userRepository = userRepository;
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Send a push notification to a single user.
     *
     * @param userId The target user's ID
     * @param title  Visible notification title
     * @param body   Visible notification body
     * @param data   Invisible data payload for Flutter navigation
     */
    public void sendNotification(UUID userId, String title, String body, Map<String, String> data) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            logger.warn("Cannot send notification — user {} not found", userId);
            return;
        }

        User user = userOpt.get();
        String fcmToken = user.getFcmToken();

        if (fcmToken == null || fcmToken.isBlank()) {
            logger.info("User {} has no FCM token — skipping push", userId);
            return;
        }

        // Build the FCM message with both notification (visible)
        // and data (silent) payloads
        Message message = Message.builder()
                .setToken(fcmToken)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .putAllData(data)
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .setAps(Aps.builder()
                                .setSound("default")
                                .build())
                        .build())
                .build();

        try {
            String response = FirebaseMessaging.getInstance().send(message);
            logger.info("FCM notification sent to user {}: {}", userId, response);
            vibeMetrics.recordFcmSuccess();
        } catch (FirebaseMessagingException e) {
            logger.error("FCM send failed for user {}: {}", userId, e.getMessage());
            vibeMetrics.recordFcmFailed();

            // Handle specific error codes
            if (e.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED) {
                // Token is stale — device uninstalled the app or token rotated
                user.setFcmToken(null);
                userRepository.save(user);
                logger.info("Cleared stale FCM token for user {}", userId);
            } else if (e.getMessagingErrorCode() == MessagingErrorCode.INVALID_ARGUMENT) {
                logger.warn("Malformed FCM token for user {} — skipping", userId);
            } else if (e.getMessagingErrorCode() == MessagingErrorCode.QUOTA_EXCEEDED) {
                logger.warn("FCM quota exceeded — notification to user {} dropped", userId);
            }
        }
    }

    /**
     * Send the same notification to multiple users.
     * Runs sequentially for simplicity — batching is a future optimization.
     */
    public void sendToMultipleUsers(List<UUID> userIds, String title, String body,
                                     Map<String, String> data) {
        for (UUID userId : userIds) {
            sendNotification(userId, title, body, data);
        }
    }
}
