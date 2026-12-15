package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long id) {
        return projectRepository.findById(id).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        List<Project> projects = projectRepository.findProjectsBySkill(skill);
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        List<Project> projects = projectRepository.findProjectsByOwnerId(developerId);
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequestDTO dto) {
        Optional<Developer> ownerOpt = developerRepository.findById(dto.getOwnerId());
        if (ownerOpt.isEmpty()) {
            return null;
        }

        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());
        project.setOwner(ownerOpt.get());
        project.setTechStack(resolveSkills(dto.getTechStack()));

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Optional<Project> projectOpt = projectRepository.findById(id);
        Optional<Developer> ownerOpt = developerRepository.findById(dto.getOwnerId());
        if (projectOpt.isEmpty() || ownerOpt.isEmpty()) {
            return null;
        }

        Project existing = projectOpt.get();
        existing.setProjectTitle(dto.getProjectTitle());
        existing.setDescription(dto.getDescription());
        existing.setGithubUrl(dto.getGithubUrl());
        existing.setOwner(ownerOpt.get());
        existing.setTechStack(resolveSkills(dto.getTechStack()));

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, PatchProjectRequestDTO dto) {
        Optional<Project> projectOpt = projectRepository.findById(id);
        if (projectOpt.isEmpty()) {
            return null;
        }

        Project existing = projectOpt.get();

        if (dto.getProjectTitle() != null) {
            existing.setProjectTitle(dto.getProjectTitle());
        }
        if (dto.getDescription() != null) {
            existing.setDescription(dto.getDescription());
        }
        if (dto.getGithubUrl() != null) {
            existing.setGithubUrl(dto.getGithubUrl());
        }
        if (dto.getOwnerId() != null) {
            Optional<Developer> ownerOpt = developerRepository.findById(dto.getOwnerId());
            if (ownerOpt.isEmpty()) {
                return null;
            }
            existing.setOwner(ownerOpt.get());
        }
        if (dto.getTechStack() != null) {
            existing.setTechStack(resolveSkills(dto.getTechStack()));
        }

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public boolean projectExists(Long id) {
        return projectRepository.existsById(id);
    }

    @Override
    public boolean developerExists(Long developerId) {
        return developerRepository.existsById(developerId);
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> resolved = new ArrayList<>();
        if (skillNames == null) {
            return resolved;
        }
        for (String skillName : skillNames) {
            if (skillName == null || skillName.isBlank()) {
                continue;
            }
            String trimmed = skillName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            resolved.add(skill);
        }
        return resolved;
    }

    private ProjectResponse toResponse(Project project) {
        List<String> skillNames = new ArrayList<>();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                skillNames.add(skill.getName());
            }
        }

        Long ownerId = null;
        String ownerName = null;
        if (project.getOwner() != null) {
            ownerId = project.getOwner().getDeveloperId();
            ownerName = project.getOwner().getName();
        }

        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getDescription(),
                project.getGithubUrl(),
                ownerId,
                ownerName,
                skillNames,
                project.getCreatedAt()
        );
    }

}
