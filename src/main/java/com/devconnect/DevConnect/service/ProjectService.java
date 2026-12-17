package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    /* empty if the ID does not exist */
    Optional<ProjectResponse> getProjectById(Long projectId);

    /* case-insensitive exact skill match, empty list if none */
    List<ProjectResponse> getProjectBySkill(String skill);

    /* projects owned by OR joined by the developer; 404 if the developer does not exist */
    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    /* 404 if the owner or a member developer does not exist, 409 on duplicate members */
    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
