package com.vibeapp.backend.dto;

import java.util.UUID;

/**
 * DTO for returning user information WITHOUT the password.
 *
 * WHY NOT RETURN THE USER ENTITY DIRECTLY?
 * The User entity contains the hashed password field.
 * If we serialized it to JSON, the hash would be visible
 * in the API response — a security risk. This DTO includes
 * only the fields we want to expose to the client.
 */
public class UserDto {

    private UUID id;
    private String name;
    private String email;
    private Integer age;
    private String bio;
    private String intent;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
}
