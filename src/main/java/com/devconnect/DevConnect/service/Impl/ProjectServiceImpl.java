package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long id) {
        return projectStore.get(id);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        List<Project> projectsWithSkill = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (project.getTechStack() != null) {
                for (Skill tech : project.getTechStack()) {
                    if (tech.getName() != null && tech.getName().equalsIgnoreCase(skill)) {
                        projectsWithSkill.add(project);
                        break;
                    }
                }
            }
        }
        return projectsWithSkill;
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long id) {
        List<Project> developerProjects = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (project.getOwner() != null && id.equals(project.getOwner().getDeveloperId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project createProject(Project project) {
        project.setProjectId(counter.getAndIncrement());
        projectStore.put(project.getProjectId(), project);
        return project;
    }

    @Override
    public Project replaceProject(Long id, Project project) {
        if (!projectStore.containsKey(id)) {
            return null;
        }
        project.setProjectId(id);
        projectStore.put(id, project);
        return project;
    }

    @Override
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project existingProject = projectStore.get(id);
        if (existingProject == null) {
            return null;
        }

        if (updatedValues.containsKey("projectTitle")) {
            existingProject.setProjectTitle((String) updatedValues.get("projectTitle"));
        }
        if (updatedValues.containsKey("description")) {
            existingProject.setDescription((String) updatedValues.get("description"));
        }
        if (updatedValues.containsKey("githubUrl")) {
            existingProject.setGithubUrl((String) updatedValues.get("githubUrl"));
        }

        return existingProject;
    }

}
