package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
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

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        List<ProjectResponse> projects = projectService.getAllProjects();

        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        Optional<ProjectResponse> project = projectService.getProjectById(id);

        if (project.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(project.get());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectsBySkill(@RequestParam String skill) {
        List<ProjectResponse> projects = projectService.getProjectsBySkill(skill);

        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(projects);
    }

    @GetMapping("/developers/{id}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloperId(@PathVariable Long id) {
        if (!projectService.developerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        List<ProjectResponse> projects = projectService.getProjectsByDeveloperId(id);

        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequestDTO createProjectRequestDTO) {
        if (!projectService.developerExists(createProjectRequestDTO.getOwnerId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        ProjectResponse newProject = projectService.createProject(createProjectRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProjectRequestDTO updateProjectRequestDTO) {
        if (!projectService.projectExists(id) ||
                !projectService.developerExists(updateProjectRequestDTO.getOwnerId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        ProjectResponse updatedProject = projectService.replaceProject(id, updateProjectRequestDTO);
        return ResponseEntity.ok(updatedProject);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody PatchProjectRequestDTO patchProjectRequestDTO) {
        if (!projectService.projectExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (patchProjectRequestDTO.getOwnerId() != null &&
                !projectService.developerExists(patchProjectRequestDTO.getOwnerId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        ProjectResponse updatedProject = projectService.updateProject(id, patchProjectRequestDTO);
        return ResponseEntity.ok(updatedProject);
    }

}
