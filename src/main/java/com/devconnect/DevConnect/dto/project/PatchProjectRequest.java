package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{projectId} (partial update).
 * Omitted fields AND fields sent as explicit null are left unchanged.
 * gitHubUrl: empty string "" clears it. skills / members: if sent, they replace the whole list ([] clears).
 */
public class PatchProjectRequest {

    // optional - null/omitted = leave unchanged
    private String projectTitle;

    // optional - null/omitted = leave unchanged
    private String projectDescription;

    // optional - null/omitted = leave unchanged
    private Long ownerId;

    // optional - null/omitted = leave unchanged
    private List<String> skills;

    // optional - null/omitted = leave unchanged
    private String gitHubUrl;

    // optional - null/omitted = leave unchanged
    private List<ProjectMemberRequest> members;

    public PatchProjectRequest() {}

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
