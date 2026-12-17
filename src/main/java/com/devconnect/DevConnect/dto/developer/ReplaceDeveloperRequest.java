package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request body for PUT /api/v1/developers/{id} (full update).
 * Every required field must be sent. Optional fields that are omitted/null are CLEARED
 * (skills becomes empty, city/githubUrl/linkedInUrl become null).
 */
public class ReplaceDeveloperRequest {

    // required (max 100 chars)
    private String name;

    // required, unique (max 255 chars)
    private String email;

    // required, unique (max 255 chars)
    private String phoneNumber;

    // required (max 1000 chars)
    private String bio;

    // required, 0 to 60
    private Double yearsOfExperience;

    // optional
    private String city;

    // optional
    private String githubUrl;

    // optional
    private String linkedInUrl;

    // optional list of skill names (created in the skills table if new)
    private List<String> skills;

    public ReplaceDeveloperRequest() {}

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

}
