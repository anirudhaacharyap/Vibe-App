package com.vibeapp.backend.dto.graphql;

import java.util.List;

public class UserProfileDto {

    private String id;
    private String name;
    private Integer age;
    private String bio;
    private String intent;
    private MusicProfileDto musicProfile;
    private List<GraphQLCrossedPathDto> crossedPaths;
    private MatchStatusDto matchStatus;
    private Double distanceMeters;

    public UserProfileDto() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public MusicProfileDto getMusicProfile() {
        return musicProfile;
    }

    public void setMusicProfile(MusicProfileDto musicProfile) {
        this.musicProfile = musicProfile;
    }

    public List<GraphQLCrossedPathDto> getCrossedPaths() {
        return crossedPaths;
    }

    public void setCrossedPaths(List<GraphQLCrossedPathDto> crossedPaths) {
        this.crossedPaths = crossedPaths;
    }

    public MatchStatusDto getMatchStatus() {
        return matchStatus;
    }

    public void setMatchStatus(MatchStatusDto matchStatus) {
        this.matchStatus = matchStatus;
    }

    public Double getDistanceMeters() {
        return distanceMeters;
    }

    public void setDistanceMeters(Double distanceMeters) {
        this.distanceMeters = distanceMeters;
    }
}
