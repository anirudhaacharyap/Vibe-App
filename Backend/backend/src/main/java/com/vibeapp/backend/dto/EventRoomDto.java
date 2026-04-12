package com.vibeapp.backend.dto;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * EventRoomDto — Sent to Flutter to display Event Mode.
 * Includes a countdown timer (minutesRemaining) so the UI
 * can show how long the event room stays active.
 */
public class EventRoomDto {

    private UUID eventRoomId;
    private Integer userCount;
    private LocalDateTime expiresAt;
    private long minutesRemaining;
    private List<EventMemberDto> members;

    public EventRoomDto() {}

    public EventRoomDto(UUID eventRoomId, Integer userCount,
                        LocalDateTime expiresAt, List<EventMemberDto> members) {
        this.eventRoomId = eventRoomId;
        this.userCount = userCount;
        this.expiresAt = expiresAt;
        this.minutesRemaining = ChronoUnit.MINUTES.between(
                LocalDateTime.now(), expiresAt);
        this.members = members;
    }

    public UUID getEventRoomId() { return eventRoomId; }
    public void setEventRoomId(UUID eventRoomId) { this.eventRoomId = eventRoomId; }

    public Integer getUserCount() { return userCount; }
    public void setUserCount(Integer userCount) { this.userCount = userCount; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public long getMinutesRemaining() { return minutesRemaining; }
    public void setMinutesRemaining(long minutesRemaining) { this.minutesRemaining = minutesRemaining; }

    public List<EventMemberDto> getMembers() { return members; }
    public void setMembers(List<EventMemberDto> members) { this.members = members; }
}
