package com.vibeapp.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class CrossedPathDto {

    private UUID encounterId;
    private UUID otherUserId;
    private String otherUserName;
    private Integer otherUserAge;
    private LocalDateTime encounteredAt;
    private String locationHint;
    private boolean alreadyMatched;

    public CrossedPathDto() {
    }

    public CrossedPathDto(UUID encounterId, UUID otherUserId, String otherUserName, Integer otherUserAge, LocalDateTime encounteredAt, String locationHint, boolean alreadyMatched) {
        this.encounterId = encounterId;
        this.otherUserId = otherUserId;
        this.otherUserName = otherUserName;
        this.otherUserAge = otherUserAge;
        this.encounteredAt = encounteredAt;
        this.locationHint = locationHint;
        this.alreadyMatched = alreadyMatched;
    }

    // Getters and Setters

    public UUID getEncounterId() {
        return encounterId;
    }

    public void setEncounterId(UUID encounterId) {
        this.encounterId = encounterId;
    }

    public UUID getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(UUID otherUserId) {
        this.otherUserId = otherUserId;
    }

    public String getOtherUserName() {
        return otherUserName;
    }

    public void setOtherUserName(String otherUserName) {
        this.otherUserName = otherUserName;
    }

    public Integer getOtherUserAge() {
        return otherUserAge;
    }

    public void setOtherUserAge(Integer otherUserAge) {
        this.otherUserAge = otherUserAge;
    }

    public LocalDateTime getEncounteredAt() {
        return encounteredAt;
    }

    public void setEncounteredAt(LocalDateTime encounteredAt) {
        this.encounteredAt = encounteredAt;
    }

    public String getLocationHint() {
        return locationHint;
    }

    public void setLocationHint(String locationHint) {
        this.locationHint = locationHint;
    }

    public boolean isAlreadyMatched() {
        return alreadyMatched;
    }

    public void setAlreadyMatched(boolean alreadyMatched) {
        this.alreadyMatched = alreadyMatched;
    }
}
