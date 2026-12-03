package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/projects")
@RestController
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public Project create(@RequestBody Project project) {
        return projectService.createProject(project);
    }

    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/search")
    public List<Project> getProjectsBySkill(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }

}
