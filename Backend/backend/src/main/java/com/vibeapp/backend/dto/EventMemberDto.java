package com.vibeapp.backend.dto;

import java.util.UUID;

/**
 * EventMemberDto — Represents one user in an Event Room.
 * Flutter shows these as swipeable cards in Event Mode.
 */
public class EventMemberDto {

    private UUID userId;
    private String name;
    private Integer age;
    private String intent;
    private boolean alreadyMatched;

    public EventMemberDto() {}

    public EventMemberDto(UUID userId, String name, Integer age,
                          String intent, boolean alreadyMatched) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.intent = intent;
        this.alreadyMatched = alreadyMatched;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }

    public boolean isAlreadyMatched() { return alreadyMatched; }
    public void setAlreadyMatched(boolean alreadyMatched) { this.alreadyMatched = alreadyMatched; }
}
