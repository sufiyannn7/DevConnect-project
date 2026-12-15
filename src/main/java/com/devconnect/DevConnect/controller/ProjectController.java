package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @RequestBody CreateProjectRequest request) {
        ProjectResponse created = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        return projectService.getProjectById(projectId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectsBySkill(
            @RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectsByDeveloperId(
            @PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(developerId));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long projectId,
            @RequestBody ReplaceProjectRequest request) {
        ProjectResponse updated = projectService.replaceProject(projectId, request);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> patchProject(
            @PathVariable Long projectId,
            @RequestBody PatchProjectRequest request) {
        ProjectResponse updated = projectService.patchProject(projectId, request);
        return ResponseEntity.ok(updated);
    }
}
