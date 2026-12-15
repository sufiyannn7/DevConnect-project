package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(developerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.findBySkillNameIgnoreCase(skill.trim()).stream()
                .map(developerMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        requireNonBlank(request.getName(), "name");
        requireNonBlank(request.getEmail(), "email");
        requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        requireNonBlank(request.getBio(), "bio");

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();

        if (developerRepository.findByEmail(email).isPresent()
                || developerRepository.findByPhoneNumber(phoneNumber).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer with this email or phone number already exists"
            );
        }

        Developer developer = new Developer(request.getName().trim(), email, phoneNumber);
        developer.setBio(request.getBio().trim());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(resolveSkills(request.getSkillIds(), request.getSkills()));

        Developer saved = developerRepository.saveAndFlush(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + id));

        requireNonBlank(request.getName(), "name");
        requireNonBlank(request.getEmail(), "email");
        requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        requireNonBlank(request.getBio(), "bio");

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();

        if (developerRepository.existsByEmailAndIdNot(email, id)
                || developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses this email or phone number"
            );
        }

        existing.setName(request.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(request.getBio().trim());
        existing.setCity(request.getCity());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setGithubInURL(request.getGithubUrl());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setSkills(resolveSkills(request.getSkillIds(), request.getSkills()));

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse patchDeveloper(Long id, PatchDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + id));

        if (request.hasName()) {
            requireNonBlank(request.getName(), "name");
            existing.setName(request.getName().trim());
        }

        if (request.hasEmail()) {
            requireNonBlank(request.getEmail(), "email");
            String email = request.getEmail().trim();
            if (developerRepository.existsByEmailAndIdNot(email, id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another developer already uses this email"
                );
            }
            existing.setEmail(email);
        }

        if (request.hasPhoneNumber()) {
            requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            String phoneNumber = request.getPhoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another developer already uses this phone number"
                );
            }
            existing.setPhoneNumber(phoneNumber);
        }

        if (request.hasBio()) {
            requireNonBlank(request.getBio(), "bio");
            existing.setBio(request.getBio().trim());
        }

        if (request.hasCity()) {
            existing.setCity(request.getCity());
        }

        if (request.hasYearsOfExperience()) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }

        if (request.hasGithubUrl()) {
            existing.setGithubInURL(request.getGithubUrl());
        }

        if (request.hasLinkedInUrl()) {
            existing.setLinkedInURL(request.getLinkedInUrl());
        }

        if (request.hasSkillIds() || request.hasSkills()) {
            existing.setSkills(resolveSkills(request.getSkillIds(), request.getSkills()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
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
