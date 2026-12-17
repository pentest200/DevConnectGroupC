package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/v1/projects  -> 200 (empty list if there are no projects)
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /api/v1/projects/{projectId}  -> 200 or 404
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        Optional<ProjectResponse> project = projectService.getProjectById(projectId);

        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(project.get());
    }

    // GET /api/v1/projects/search?skill=Java  -> 200 (empty list when nothing matches)
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectBySkill(skill));
    }

    // GET /api/v1/projects/developer/{developerId}  -> 200 (empty list if none) or 404 if developer unknown
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectByDeveloperId(developerId));
    }

    // POST /api/v1/projects  -> 201, 400, 404 (unknown owner/member) or 409 (duplicate member)
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    // PUT /api/v1/projects/{projectId}  -> 200, 400, 404 or 409
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long projectId,
                                                          @RequestBody ReplaceProjectRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(projectId, request));
    }

    // PATCH /api/v1/projects/{projectId}  -> 200, 400, 404 or 409
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long projectId,
                                                         @RequestBody PatchProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }

}
