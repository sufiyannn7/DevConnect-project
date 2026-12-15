package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.common.SkillSummaryDto;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private String gitHubUrl;
    private ProjectOwnerSummaryDto owner;
    private List<ProjectMemberSummaryDto> members;
    private List<SkillSummaryDto> techStack;
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public ProjectOwnerSummaryDto getOwner() {
        return owner;
    }

    public void setOwner(ProjectOwnerSummaryDto owner) {
        this.owner = owner;
    }

    public List<ProjectMemberSummaryDto> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDto> members) {
        this.members = members;
    }

    public List<SkillSummaryDto> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillSummaryDto> techStack) {
        this.techStack = techStack;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }
}
