package com.vibeapp.backend.service;

import java.util.Map;

/**
 * NotificationPayloads — Static factory methods for each notification type.
 *
 * Keeps all notification content (titles, bodies, data payloads) in one
 * consistent place. The "type" field in the data payload tells Flutter
 * which handler to invoke. The "navigate" field tells Flutter which
 * screen to open when the notification is tapped.
 */
public class NotificationPayloads {

    // =========================================================
    // MATCH — "It's a match!"
    // =========================================================

    public static String matchTitle() {
        return "It's a match! \uD83C\uDF89";
    }

    public static String matchBody(String otherName) {
        return "You and " + otherName + " liked each other";
    }

    public static Map<String, String> matchData(String matchId, String matchedUserName) {
        return Map.of(
                "type", "MATCH",
                "matchId", matchId,
                "navigate", "chat"
        );
    }

    // =========================================================
    // ENCOUNTER REVEAL — "Someone crossed your path"
    // =========================================================

    public static String encounterRevealTitle() {
        return "Someone crossed your path \uD83D\uDC63";
    }

    public static String encounterRevealBody() {
        return "A profile from earlier has been revealed";
    }

    public static Map<String, String> encounterRevealData(String encounterId, String otherUserId) {
        return Map.of(
                "type", "ENCOUNTER_REVEAL",
                "encounterId", encounterId,
                "otherUserId", otherUserId,
                "navigate", "crossed_paths"
        );
    }

    // =========================================================
    // EVENT MODE — "Event Mode is active near you"
    // =========================================================

    public static String eventModeTitle() {
        return "Event Mode is active near you \uD83C\uDFB6";
    }

    public static String eventModeBody(int userCount) {
        return userCount + " people from Vibe are nearby";
    }

    public static Map<String, String> eventModeData(String eventRoomId) {
        return Map.of(
                "type", "EVENT_MODE",
                "eventRoomId", eventRoomId,
                "navigate", "event_mode"
        );
    }

    // =========================================================
    // NEW MESSAGE — "John sent you a message"
    // =========================================================

    public static String newMessageTitle(String senderName) {
        return senderName + " sent you a message";
    }

    public static String newMessageBody(String content) {
        int maxLen = 50;
        return content.length() > maxLen
                ? content.substring(0, maxLen) + "..."
                : content;
    }

    public static Map<String, String> newMessageData(String matchId, String senderName) {
        return Map.of(
                "type", "NEW_MESSAGE",
                "matchId", matchId,
                "senderName", senderName,
                "navigate", "chat"
        );
    }
}
