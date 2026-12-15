package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.common.SkillSummaryDto;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectSummaryResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private String gitHubUrl;
    private Long ownerId;
    private String ownerName;
    private List<Long> memberIds;
    private List<SkillSummaryDto> techStack;
    private LocalDateTime projectCreatedAt;

    public ProjectSummaryResponse() {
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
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
