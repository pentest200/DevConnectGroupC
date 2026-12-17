package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{projectId} (full update).
 * Required fields must be sent. Optional fields that are omitted/null are CLEARED
 * (skills and members become empty, gitHubUrl becomes null).
 */
public class ReplaceProjectRequest {

    // required (max 255 chars)
    private String projectTitle;

    // required (max 1000 chars)
    private String projectDescription;

    // required - id of an existing developer
    private Long ownerId;

    // optional list of skill names
    private List<String> skills;

    // optional
    private String gitHubUrl;

    // optional list of team members
    private List<ProjectMemberRequest> members;

    public ReplaceProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
    }

}
