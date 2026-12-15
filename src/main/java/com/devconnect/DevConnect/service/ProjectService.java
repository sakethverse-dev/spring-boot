package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    Optional<ProjectResponse> getProjectById(Long id);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequestDTO createProjectRequestDTO);

    ProjectResponse replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    ProjectResponse updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);

    boolean projectExists(Long id);

    boolean developerExists(Long developerId);

}
