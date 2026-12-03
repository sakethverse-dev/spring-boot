package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;

public interface ProjectService {

    Project createProject(Project newProject);

    List<Project> getAllProjects();

    List<Project> getProjectsBySkill(String skill);

    

}
