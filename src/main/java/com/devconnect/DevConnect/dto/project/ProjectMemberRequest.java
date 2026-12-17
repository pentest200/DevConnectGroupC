package com.devconnect.DevConnect.dto.project;

/**
 * One team member inside a project request.
 */
public class ProjectMemberRequest {

    // required - id of an existing developer
    private Long developerId;

    // optional: ADMIN, MENTOR or MEMBER (default MEMBER)
    private String role;

    public ProjectMemberRequest() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

}
