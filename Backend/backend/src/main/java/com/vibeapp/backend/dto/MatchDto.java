package com.vibeapp.backend.dto;

import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for match details shown in the "My Matches" screen.
 *
 * Contains the OTHER user's profile info (not the current user's).
 * The client uses this to display the list of people you've
 * matched with, along with when the match happened.
 */
public class MatchDto {

    private UUID matchId;
    private UUID otherUserId;
    private String otherUserName;
    private Integer otherUserAge;
    private String otherUserBio;
    private LocalDateTime matchedAt;

    /**
     * Static factory method — creates a MatchDto from a Match
     * entity and the other user's profile.
     *
     * WHY PASS currentUserId?
     * A match has userAId and userBId. We need to figure out
     * which one is the "other" person. If I'm userA, the other
     * person is userB, and vice versa.
     */
    public static MatchDto from(Match match, User otherUser, UUID currentUserId) {
        MatchDto dto = new MatchDto();
        dto.matchId = match.getId();
        dto.otherUserId = otherUser.getId();
        dto.otherUserName = otherUser.getName();
        dto.otherUserAge = otherUser.getAge();
        dto.otherUserBio = otherUser.getBio();
        dto.matchedAt = match.getMatchedAt();
        return dto;
    }

    // --- Getters and Setters ---

    public UUID getMatchId() {
        return matchId;
    }

    public void setMatchId(UUID matchId) {
        this.matchId = matchId;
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

    public String getOtherUserBio() {
        return otherUserBio;
    }

    public void setOtherUserBio(String otherUserBio) {
        this.otherUserBio = otherUserBio;
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public void setMatchedAt(LocalDateTime matchedAt) {
        this.matchedAt = matchedAt;
    }
}
