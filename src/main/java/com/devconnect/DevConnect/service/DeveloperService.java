package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    List<DeveloperSummaryResponse> getAllDevelopers();

    Optional<DeveloperResponse> getDeveloperById(Long id);

    List<DeveloperSummaryResponse> getDevelopersBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    DeveloperResponse patchDeveloper(Long id, PatchDeveloperRequest request);
}
