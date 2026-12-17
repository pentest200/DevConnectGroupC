package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} (partial update).
 * Omitted fields AND fields sent as explicit null are left unchanged.
 * For optional text fields (city, githubUrl, linkedInUrl) an empty string "" clears the value.
 * If skills is sent, it replaces the whole list ([] removes all skills).
 */
public class PatchDeveloperRequest {

    // optional - null/omitted = leave unchanged
    private String name;

    // optional - null/omitted = leave unchanged
    private String email;

    // optional - null/omitted = leave unchanged
    private String phoneNumber;

    // optional - null/omitted = leave unchanged
    private String bio;

    // optional - null/omitted = leave unchanged
    private Double yearsOfExperience;

    // optional - null/omitted = leave unchanged
    private String city;

    // optional - null/omitted = leave unchanged
    private String githubUrl;

    // optional - null/omitted = leave unchanged
    private String linkedInUrl;

    // optional - null/omitted = leave unchanged
    private List<String> skills;

    public PatchDeveloperRequest() {}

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
