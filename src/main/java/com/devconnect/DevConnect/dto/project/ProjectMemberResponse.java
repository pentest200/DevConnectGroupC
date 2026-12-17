package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;

/**
 * One team member inside a project response.
 */
public class ProjectMemberResponse {

    // 
    private Long developerId;

    // 
    private String developerName;

    // 
    private String role;

    // server generated
    private LocalDateTime joinedAt;

    public ProjectMemberResponse() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

}
