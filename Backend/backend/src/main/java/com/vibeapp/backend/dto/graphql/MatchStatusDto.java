package com.vibeapp.backend.dto.graphql;

public class MatchStatusDto {

    private boolean isMatched;
    private String matchId;
    private String matchedAt;

    public MatchStatusDto() {
    }

    public MatchStatusDto(boolean isMatched, String matchId, String matchedAt) {
        this.isMatched = isMatched;
        this.matchId = matchId;
        this.matchedAt = matchedAt;
    }

    public boolean getIsMatched() {
        return isMatched;
    }

    public void setIsMatched(boolean isMatched) {
        this.isMatched = isMatched;
    }

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public String getMatchedAt() {
        return matchedAt;
    }

    public void setMatchedAt(String matchedAt) {
        this.matchedAt = matchedAt;
    }
}
