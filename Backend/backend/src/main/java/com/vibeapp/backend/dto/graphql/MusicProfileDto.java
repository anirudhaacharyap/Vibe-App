package com.vibeapp.backend.dto.graphql;

import java.util.List;

public class MusicProfileDto {

    private List<String> topArtists;
    private Double compatibilityScore;
    private List<String> sharedArtists;
    private Boolean spotifyLinked;

    public MusicProfileDto() {
    }

    public MusicProfileDto(List<String> topArtists, Double compatibilityScore, List<String> sharedArtists, Boolean spotifyLinked) {
        this.topArtists = topArtists;
        this.compatibilityScore = compatibilityScore;
        this.sharedArtists = sharedArtists;
        this.spotifyLinked = spotifyLinked;
    }

    public List<String> getTopArtists() {
        return topArtists;
    }

    public void setTopArtists(List<String> topArtists) {
        this.topArtists = topArtists;
    }

    public Double getCompatibilityScore() {
        return compatibilityScore;
    }

    public void setCompatibilityScore(Double compatibilityScore) {
        this.compatibilityScore = compatibilityScore;
    }

    public List<String> getSharedArtists() {
        return sharedArtists;
    }

    public void setSharedArtists(List<String> sharedArtists) {
        this.sharedArtists = sharedArtists;
    }

    public Boolean getSpotifyLinked() {
        return spotifyLinked;
    }

    public void setSpotifyLinked(Boolean spotifyLinked) {
        this.spotifyLinked = spotifyLinked;
    }
}
