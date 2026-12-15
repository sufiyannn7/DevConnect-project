package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.SkillSummaryDto;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class DeveloperMapper {

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setSkills(toSkillSummaries(developer.getSkills()));
        response.setOwnedProjectIds(toOwnedProjectIds(developer.getOwnedProjects()));
        response.setJoinedProjectIds(toJoinedProjectIds(developer.getJoinedProjects()));
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public DeveloperSummaryResponse toSummaryResponse(Developer developer) {
        DeveloperSummaryResponse response = new DeveloperSummaryResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setSkills(toSkillSummaries(developer.getSkills()));
        response.setCreatedAt(developer.getCreatedAt());
        return response;
    }

    private List<SkillSummaryDto> toSkillSummaries(List<Skill> skills) {
        if (skills == null) {
            return Collections.emptyList();
        }
        return skills.stream()
                .map(skill -> new SkillSummaryDto(skill.getId(), skill.getName()))
                .toList();
    }

    private List<Long> toOwnedProjectIds(List<Project> ownedProjects) {
        if (ownedProjects == null) {
            return Collections.emptyList();
        }
        return ownedProjects.stream()
                .map(Project::getProjectId)
                .toList();
    }

    private List<Long> toJoinedProjectIds(List<ProjectMember> joinedProjects) {
        if (joinedProjects == null) {
            return Collections.emptyList();
        }
        return joinedProjects.stream()
                .map(pm -> pm.getProject().getProjectId())
                .distinct()
                .toList();
    }
}
