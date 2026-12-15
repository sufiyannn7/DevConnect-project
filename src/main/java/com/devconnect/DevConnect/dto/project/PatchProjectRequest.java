package com.devconnect.DevConnect.dto.project;

import java.util.List;

public class PatchProjectRequest {

    private String projectTitle;
    private boolean projectTitleProvided;

    private String projectDescription;
    private boolean projectDescriptionProvided;

    private String gitHubUrl;
    private boolean gitHubUrlProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private List<Long> memberIds;
    private boolean memberIdsProvided;

    private List<Long> skillIds;
    private boolean skillIdsProvided;

    private List<String> techStack;
    private boolean techStackProvided;

    public PatchProjectRequest() {
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public boolean hasProjectTitle() {
        return projectTitleProvided;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionProvided = true;
    }

    public boolean hasProjectDescription() {
        return projectDescriptionProvided;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public boolean hasGitHubUrl() {
        return gitHubUrlProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean hasOwnerId() {
        return ownerIdProvided;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
        this.memberIdsProvided = true;
    }

    public boolean hasMemberIds() {
        return memberIdsProvided;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    public boolean hasSkillIds() {
        return skillIdsProvided;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackProvided = true;
    }

    public boolean hasTechStack() {
        return techStackProvided;
    }
}
