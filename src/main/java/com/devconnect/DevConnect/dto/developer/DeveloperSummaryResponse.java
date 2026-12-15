package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.common.SkillSummaryDto;

import java.time.LocalDateTime;
import java.util.List;

public class DeveloperSummaryResponse {

    private Long id;
    private String name;
    private String email;
    private String city;
    private Double yearsOfExperience;
    private List<SkillSummaryDto> skills;
    private LocalDateTime createdAt;

    public DeveloperSummaryResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<SkillSummaryDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillSummaryDto> skills) {
        this.skills = skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
