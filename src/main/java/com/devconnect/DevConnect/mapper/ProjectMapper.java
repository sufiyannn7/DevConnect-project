package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.SkillSummaryDto;
import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDto;
import com.devconnect.DevConnect.dto.project.ProjectOwnerSummaryDto;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setOwner(toOwnerSummary(project.getProjectOwner()));
        response.setMembers(toMemberSummaries(project.getMembers()));
        response.setTechStack(toSkillSummaries(project.getTechStack()));
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    public ProjectSummaryResponse toSummaryResponse(Project project) {
        ProjectSummaryResponse response = new ProjectSummaryResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }
        response.setMemberIds(toMemberIds(project.getMembers()));
        response.setTechStack(toSkillSummaries(project.getTechStack()));
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    private ProjectOwnerSummaryDto toOwnerSummary(Developer owner) {
        if (owner == null) {
            return null;
        }
        return new ProjectOwnerSummaryDto(owner.getId(), owner.getName(), owner.getEmail());
    }

    private List<ProjectMemberSummaryDto> toMemberSummaries(List<ProjectMember> members) {
        if (members == null) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(pm -> new ProjectMemberSummaryDto(
                        pm.getDeveloper().getId(),
                        pm.getDeveloper().getName(),
                        pm.getRole(),
                        pm.getJoinedAt()))
                .toList();
    }

    private List<Long> toMemberIds(List<ProjectMember> members) {
        if (members == null) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(pm -> pm.getDeveloper().getId())
                .toList();
    }

    private List<SkillSummaryDto> toSkillSummaries(List<Skill> skills) {
        if (skills == null) {
            return Collections.emptyList();
        }
        return skills.stream()
                .map(skill -> new SkillSummaryDto(skill.getId(), skill.getName()))
                .toList();
    }
}
