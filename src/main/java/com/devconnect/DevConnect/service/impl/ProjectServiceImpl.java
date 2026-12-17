package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    // ─── Read operations ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return toResponses(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        String skillName = cleanText(skill, "skill", 255, true);
        return toResponses(projectRepository.searchBySkill(skillName));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Developer not found with id " + developerId);
        }
        return toResponses(projectRepository.findProjectsByDeveloperId(developerId));
    }

    // ─── Create ──────────────────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw badRequest("Request body is required");
        }
        Project project = new Project();
        fillAllFields(project, request.getProjectTitle(), request.getProjectDescription(),
                request.getOwnerId(), request.getSkills(), request.getGitHubUrl(),
                request.getMembers());

        // projectId and projectCreatedAt are server-controlled (generated id + @PrePersist).
        return toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── PUT: full update ────────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project project = findOrThrow(projectId);
        if (request == null) {
            throw badRequest("Request body is required");
        }
        // Optional fields missing in a PUT are cleared (skills/members become empty).
        fillAllFields(project, request.getProjectTitle(), request.getProjectDescription(),
                request.getOwnerId(), request.getSkills(), request.getGitHubUrl(),
                request.getMembers());

        return toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── PATCH: partial update ───────────────────────────────────

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findOrThrow(projectId);
        if (request == null) {
            throw badRequest("Request body is required");
        }

        // null (omitted or explicit null) = leave the field unchanged.
        if (request.getProjectTitle() != null) {
            project.setProjectTitle(cleanText(request.getProjectTitle(), "projectTitle", 255, true));
        }
        if (request.getProjectDescription() != null) {
            project.setProjectDescription(
                    cleanText(request.getProjectDescription(), "projectDescription", 1000, true));
        }
        if (request.getOwnerId() != null) {
            project.setProjectOwner(findOwnerOrThrow(request.getOwnerId()));
        }
        if (request.getGitHubUrl() != null) {
            // "" clears the value
            project.setGitHubUrl(cleanText(request.getGitHubUrl(), "gitHubUrl", 255, false));
        }
        if (request.getSkills() != null) {
            project.setSkills(cleanSkills(request.getSkills()));
        }
        if (request.getMembers() != null) {
            syncMembers(project, request.getMembers());
        }

        return toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Project findOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id " + projectId));
    }

    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner developer not found with id " + ownerId));
    }

    /** Validates and applies every editable field (used by POST and PUT). */
    private void fillAllFields(Project project, String title, String description, Long ownerId,
                               List<String> skills, String gitHubUrl,
                               List<ProjectMemberRequest> members) {
        String cleanTitle = cleanText(title, "projectTitle", 255, true);
        String cleanDescription = cleanText(description, "projectDescription", 1000, true);
        if (ownerId == null) {
            throw badRequest("ownerId is required");
        }
        String cleanGitHub = cleanText(gitHubUrl, "gitHubUrl", 255, false);
        List<String> cleanSkillList = cleanSkills(skills);
        Developer owner = findOwnerOrThrow(ownerId);

        project.setProjectTitle(cleanTitle);
        project.setProjectDescription(cleanDescription);
        project.setProjectOwner(owner);
        project.setGitHubUrl(cleanGitHub);
        project.setSkills(cleanSkillList);
        syncMembers(project, members == null ? new ArrayList<>() : members);
    }

    /**
     * Makes the project's members match the requested list:
     * existing members keep their row (role is updated), new developers are added,
     * developers that are not in the list are removed (orphanRemoval).
     * Every developerId is resolved through the repository first.
     */
    private void syncMembers(Project project, List<ProjectMemberRequest> requests) {
        // 1) validate everything before touching the project
        Map<Long, ProjectMemberRole> roles = new LinkedHashMap<>();
        Map<Long, Developer> developers = new LinkedHashMap<>();
        for (ProjectMemberRequest memberRequest : requests) {
            if (memberRequest == null || memberRequest.getDeveloperId() == null) {
                throw badRequest("Each member needs a developerId");
            }
            Long developerId = memberRequest.getDeveloperId();
            if (roles.containsKey(developerId)) {
                // same rule as the unique (developer_id, project_id) constraint on ProjectMember
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Developer " + developerId + " is listed more than once as a member");
            }
            Developer developer = developerRepository.findById(developerId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Member developer not found with id " + developerId));
            roles.put(developerId, parseRole(memberRequest.getRole()));
            developers.put(developerId, developer);
        }

        // 2) remove members that are no longer listed
        project.getMembers().removeIf(m -> !roles.containsKey(m.getDeveloper().getId()));

        // 3) update existing members / add new ones
        for (Map.Entry<Long, ProjectMemberRole> entry : roles.entrySet()) {
            ProjectMember existing = null;
            for (ProjectMember member : project.getMembers()) {
                if (member.getDeveloper().getId().equals(entry.getKey())) {
                    existing = member;
                    break;
                }
            }
            if (existing != null) {
                existing.setRole(entry.getValue());
            } else {
                ProjectMember member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(developers.get(entry.getKey()));
                member.setRole(entry.getValue());
                project.getMembers().add(member);
            }
        }
    }

    private ProjectMemberRole parseRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return ProjectMemberRole.MEMBER;
        }
        try {
            return ProjectMemberRole.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw badRequest("role must be one of ADMIN, MENTOR, MEMBER");
        }
    }

    /** Trims skill names, rejects blanks and removes duplicates (case-insensitive). */
    private List<String> cleanSkills(List<String> skills) {
        Map<String, String> unique = new LinkedHashMap<>();
        if (skills != null) {
            for (String skill : skills) {
                String clean = cleanText(skill, "skills (each skill name)", 255, true);
                unique.putIfAbsent(clean.toLowerCase(), clean);
            }
        }
        return new ArrayList<>(unique.values());
    }

    private String cleanText(String value, String field, int maxLength, boolean required) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            if (required) {
                throw badRequest(field + " is required and must not be blank");
            }
            return null;
        }
        if (trimmed.length() > maxLength) {
            throw badRequest(field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    // ─── Entity -> DTO mapping ───────────────────────────────────

    private List<ProjectResponse> toResponses(List<Project> projects) {
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(new ArrayList<>(project.getSkills()));
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());

        DeveloperSummaryResponse owner = new DeveloperSummaryResponse();
        owner.setId(project.getProjectOwner().getId());
        owner.setName(project.getProjectOwner().getName());
        response.setOwner(owner);

        List<ProjectMemberResponse> members = new ArrayList<>();
        for (ProjectMember member : project.getMembers()) {
            ProjectMemberResponse memberResponse = new ProjectMemberResponse();
            memberResponse.setDeveloperId(member.getDeveloper().getId());
            memberResponse.setDeveloperName(member.getDeveloper().getName());
            memberResponse.setRole(member.getRole().name());
            memberResponse.setJoinedAt(member.getJoinedAt());
            members.add(memberResponse);
        }
        response.setMembers(members);
        return response;
    }
}
