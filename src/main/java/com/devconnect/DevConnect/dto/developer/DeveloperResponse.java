package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DeveloperResponse {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedInUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Long> skillIds = new ArrayList<>();
    private List<String> skillNames = new ArrayList<>();

    public static DeveloperResponse from(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.id = developer.getId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.city = developer.getCity();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.githubUrl = developer.getGithubInURL();
        response.linkedInUrl = developer.getLinkedInURL();
        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();

        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                response.skillIds.add(skill.getId());
                response.skillNames.add(skill.getName());
            }
        }
        return response;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBio() { return bio; }
    public String getCity() { return city; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public String getGithubUrl() { return githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Long> getSkillIds() { return skillIds; }
    public List<String> getSkillNames() { return skillNames; }
}
