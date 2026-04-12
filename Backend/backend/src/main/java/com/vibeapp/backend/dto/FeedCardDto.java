package com.vibeapp.backend.dto;

import com.vibeapp.backend.model.User;

import java.util.UUID;

/**
 * FeedCardDto — The data shown on each card in the swipe feed.
 *
 * This is what the mobile app receives for each nearby user.
 * It includes the user's profile info PLUS a computed ranking
 * score that determines card order.
 *
 * SCORING FORMULA:
 *   finalScore = 0.4 * proximityScore + 0.6 * musicScore
 *
 * proximityScore uses a decay function: 1 / (1 + distance/1000)
 *   - At 0 metres:   1.0 / (1 + 0)     = 1.0   (perfect)
 *   - At 1,000m:     1.0 / (1 + 1)     = 0.5
 *   - At 5,000m:     1.0 / (1 + 5)     = 0.167
 *   - At 15,000m:    1.0 / (1 + 15)    = 0.0625
 *
 * The 1/(1+x) formula is nice because:
 *   - It always returns a value between 0 and 1
 *   - It drops off quickly for nearby distances (where it matters)
 *   - It flattens out for far distances (15km vs 20km doesn't matter much)
 *   - Dividing by 1000 means the "half-life" is 1 km
 *
 * musicScore is hardcoded to 0.5 for now — real scoring comes
 * in Phase 2 when we integrate Spotify embeddings.
 */
public class FeedCardDto {

    private UUID id;
    private String name;
    private Integer age;
    private String bio;
    private String intent;
    private double distanceMeters;
    private double musicScore;
    private double finalScore;
    private boolean inSameEvent;

    /**
     * Static factory method — creates a FeedCardDto from a User
     * entity, a pre-computed distance, and a real music score.
     *
     * WHY A FACTORY METHOD INSTEAD OF A CONSTRUCTOR?
     * It keeps the scoring logic in one place. Every caller
     * that creates a FeedCardDto gets consistent scoring.
     */
    public static FeedCardDto from(User user, double distanceMeters, double musicScore) {
        // Proximity score: decays from 1.0 at 0m to ~0.06 at 15km
        double proximityScore = 1.0 / (1.0 + distanceMeters / 1000.0);

        // Weighted average: proximity (40%) + music taste (60%)
        // Music taste matters more than distance for social discovery
        double finalScore = 0.4 * proximityScore + 0.6 * musicScore;

        FeedCardDto dto = new FeedCardDto();
        dto.id = user.getId();
        dto.name = user.getName();
        dto.age = user.getAge();
        dto.bio = user.getBio();
        dto.intent = user.getIntent();
        dto.distanceMeters = distanceMeters;
        dto.musicScore = musicScore;
        dto.finalScore = finalScore;
        return dto;
    }

    // --- Getters and Setters ---

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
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

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public void setDistanceMeters(double distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    public double getMusicScore() {
        return musicScore;
    }

    public void setMusicScore(double musicScore) {
        this.musicScore = musicScore;
    }

    public double getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(double finalScore) {
        this.finalScore = finalScore;
    }

    public boolean isInSameEvent() {
        return inSameEvent;
    }

    public void setInSameEvent(boolean inSameEvent) {
        this.inSameEvent = inSameEvent;
    }
}
