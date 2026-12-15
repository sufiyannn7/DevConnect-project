package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkillNameIgnoreCase(skill.trim()).stream()
                .map(projectMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(projectMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        requireNonBlank(request.getProjectTitle(), "projectTitle");
        requireNonBlank(request.getProjectDescription(), "projectDescription");
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner developer not found with id: " + request.getOwnerId()));

        String title = request.getProjectTitle().trim();
        if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCase(owner.getId(), title)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns a project with title: " + title
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(request.getProjectDescription().trim());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(owner);
        project.setTechStack(resolveSkills(request.getSkillIds(), request.getTechStack()));
        syncMembers(project, request.getMemberIds());

        Project saved = projectRepository.saveAndFlush(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        requireNonBlank(request.getProjectTitle(), "projectTitle");
        requireNonBlank(request.getProjectDescription(), "projectDescription");
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner developer not found with id: " + request.getOwnerId()));

        String title = request.getProjectTitle().trim();
        if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                owner.getId(), title, projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Owner already has another project with title: " + title
            );
        }

        existing.setProjectTitle(title);
        existing.setProjectDescription(request.getProjectDescription().trim());
        existing.setGitHubUrl(request.getGitHubUrl());
        existing.setProjectOwner(owner);
        existing.setTechStack(resolveSkills(request.getSkillIds(), request.getTechStack()));
        syncMembers(existing, request.getMemberIds());

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse patchProject(Long projectId, PatchProjectRequest request) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        String targetTitle = existing.getProjectTitle();
        Developer targetOwner = existing.getProjectOwner();

        if (request.hasProjectTitle()) {
            requireNonBlank(request.getProjectTitle(), "projectTitle");
            targetTitle = request.getProjectTitle().trim();
        }

        if (request.hasProjectDescription()) {
            requireNonBlank(request.getProjectDescription(), "projectDescription");
            existing.setProjectDescription(request.getProjectDescription().trim());
        }

        if (request.hasOwnerId()) {
            if (request.getOwnerId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "ownerId cannot be null");
            }
            targetOwner = developerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Owner developer not found with id: " + request.getOwnerId()));
        }

        if (request.hasProjectTitle() || request.hasOwnerId()) {
            if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                    targetOwner.getId(), targetTitle, projectId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Owner already has another project with title: " + targetTitle
                );
            }
            existing.setProjectTitle(targetTitle);
            existing.setProjectOwner(targetOwner);
        }

        if (request.hasGitHubUrl()) {
            existing.setGitHubUrl(request.getGitHubUrl());
        }

        if (request.hasMemberIds()) {
            syncMembers(existing, request.getMemberIds());
        }

        if (request.hasSkillIds() || request.hasTechStack()) {
            existing.setTechStack(resolveSkills(request.getSkillIds(), request.getTechStack()));
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    private void syncMembers(Project project, List<Long> memberIds) {
        Map<Long, Developer> resolvedDevelopers = new LinkedHashMap<>();

        if (memberIds != null) {
            for (Long memberId : memberIds) {
                if (memberId == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member ID cannot be null");
                }
                if (!resolvedDevelopers.containsKey(memberId)) {
                    Developer developer = developerRepository.findById(memberId)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND, "Member developer not found with id: " + memberId));
                    resolvedDevelopers.put(memberId, developer);
                }
            }
        }

        project.getMembers().removeIf(pm -> !resolvedDevelopers.containsKey(pm.getDeveloper().getId()));

        Set<Long> existingMemberIds = new HashSet<>();
        for (ProjectMember pm : project.getMembers()) {
            existingMemberIds.add(pm.getDeveloper().getId());
        }

        for (Map.Entry<Long, Developer> entry : resolvedDevelopers.entrySet()) {
            if (!existingMemberIds.contains(entry.getKey())) {
                ProjectMember member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(entry.getValue());
                member.setRole(ProjectMemberRole.MEMBER);
                project.getMembers().add(member);
            }
        }
    }

    private List<Skill> resolveSkills(List<Long> skillIds, List<String> skillNames) {
        Map<Long, Skill> resolved = new LinkedHashMap<>();

        if (skillIds != null) {
            for (Long skillId : skillIds) {
                if (skillId == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill ID cannot be null");
                }
                Skill skill = skillRepository.findById(skillId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Skill not found with id: " + skillId));
                resolved.put(skill.getId(), skill);
            }
        }

        if (skillNames != null) {
            for (String rawName : skillNames) {
                if (rawName == null || rawName.isBlank()) {
                    continue;
                }
                String normalized = rawName.trim();
                Skill skill = skillRepository.findByNameIgnoreCase(normalized)
                        .orElseGet(() -> skillRepository.save(new Skill(normalized)));
                resolved.put(skill.getId(), skill);
            }
        }

        return new ArrayList<>(resolved.values());
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required and cannot be null or blank"
            );
        }
    }
}
