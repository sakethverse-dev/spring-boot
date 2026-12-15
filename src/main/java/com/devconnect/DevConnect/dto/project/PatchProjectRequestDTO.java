package com.devconnect.DevConnect.dto.project;

import org.hibernate.validator.constraints.URL;

import java.util.List;

public class PatchProjectRequestDTO {

    private String projectTitle;

    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private Long ownerId;

    private List<String> techStack;

    public PatchProjectRequestDTO() {
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }
}
