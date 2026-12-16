package com.devconnect.DevConnect.dto.project;

import java.util.List;

/*
 Same rule as PatchDeveloperRequest.
 Missing JSON fields are left alone.
 Null clears gitHubUrl, memberIds, skillIds and skills.
 Null for projectTitle, projectDescription or ownerId is rejected.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private String gitHubUrl;
    private Long ownerId;
    private List<Long> memberIds;
    private List<Long> skillIds;
    private List<String> skills;

    private boolean projectTitleSet;
    private boolean projectDescriptionSet;
    private boolean gitHubUrlSet;
    private boolean ownerIdSet;
    private boolean memberIdsSet;
    private boolean skillIdsSet;
    private boolean skillsSet;

    public boolean hasProjectTitle() { return projectTitleSet; }
    public boolean hasProjectDescription() { return projectDescriptionSet; }
    public boolean hasGitHubUrl() { return gitHubUrlSet; }
    public boolean hasOwnerId() { return ownerIdSet; }
    public boolean hasMemberIds() { return memberIdsSet; }
    public boolean hasSkillIds() { return skillIdsSet; }
    public boolean hasSkills() { return skillsSet; }

    public String getProjectTitle() { return projectTitle; }
    public String getProjectDescription() { return projectDescription; }
    public String getGitHubUrl() { return gitHubUrl; }
    public Long getOwnerId() { return ownerId; }
    public List<Long> getMemberIds() { return memberIds; }
    public List<Long> getSkillIds() { return skillIds; }
    public List<String> getSkills() { return skills; }

    public void setProjectTitle(String projectTitle) {
        this.projectTitleSet = true;
        this.projectTitle = projectTitle;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescriptionSet = true;
        this.projectDescription = projectDescription;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrlSet = true;
        this.gitHubUrl = gitHubUrl;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerIdSet = true;
        this.ownerId = ownerId;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIdsSet = true;
        this.memberIds = memberIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIdsSet = true;
        this.skillIds = skillIds;
    }

    public void setSkills(List<String> skills) {
        this.skillsSet = true;
        this.skills = skills;
    }
}
