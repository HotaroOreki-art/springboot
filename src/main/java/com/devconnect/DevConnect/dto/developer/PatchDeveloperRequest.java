package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/*
 PATCH body.
 A field that is left out of the JSON is not changed.
 A field that is sent as null is applied as null, except name, email,
 phoneNumber and bio. Those four are required columns, so a null for them is rejected.
 */
public class PatchDeveloperRequest {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private Integer yearsOfExperience;
    private String githubUrl;
    private String linkedInUrl;
    private List<Long> skillIds;

    private boolean nameSet;
    private boolean emailSet;
    private boolean phoneNumberSet;
    private boolean bioSet;
    private boolean citySet;
    private boolean yearsOfExperienceSet;
    private boolean githubUrlSet;
    private boolean linkedInUrlSet;
    private boolean skillIdsSet;

    public boolean hasName() { return nameSet; }
    public boolean hasEmail() { return emailSet; }
    public boolean hasPhoneNumber() { return phoneNumberSet; }
    public boolean hasBio() { return bioSet; }
    public boolean hasCity() { return citySet; }
    public boolean hasYearsOfExperience() { return yearsOfExperienceSet; }
    public boolean hasGithubUrl() { return githubUrlSet; }
    public boolean hasLinkedInUrl() { return linkedInUrlSet; }
    public boolean hasSkillIds() { return skillIdsSet; }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBio() { return bio; }
    public String getCity() { return city; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public String getGithubUrl() { return githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public List<Long> getSkillIds() { return skillIds; }

    public void setName(String name) {
        this.nameSet = true;
        this.name = name;
    }

    public void setEmail(String email) {
        this.emailSet = true;
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumberSet = true;
        this.phoneNumber = phoneNumber;
    }

    public void setBio(String bio) {
        this.bioSet = true;
        this.bio = bio;
    }

    public void setCity(String city) {
        this.citySet = true;
        this.city = city;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperienceSet = true;
        this.yearsOfExperience = yearsOfExperience;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrlSet = true;
        this.githubUrl = githubUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrlSet = true;
        this.linkedInUrl = linkedInUrl;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIdsSet = true;
        this.skillIds = skillIds;
    }
}
