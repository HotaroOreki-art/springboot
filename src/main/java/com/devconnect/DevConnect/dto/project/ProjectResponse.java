package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private String gitHubUrl;
    private LocalDateTime projectCreatedAt;
    private Long ownerId;
    private String ownerName;
    private List<Long> memberIds = new ArrayList<>();
    private List<String> skills = new ArrayList<>();
    private List<Long> skillIds = new ArrayList<>();
    private List<String> skillNames = new ArrayList<>();

    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.projectId = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.projectDescription = project.getProjectDescription();
        response.gitHubUrl = project.getGitHubUrl();
        response.projectCreatedAt = project.getProjectCreatedAt();

        if (project.getProjectOwner() != null) {
            response.ownerId = project.getProjectOwner().getId();
            response.ownerName = project.getProjectOwner().getName();
        }

        if (project.getMembers() != null) {
            for (ProjectMember member : project.getMembers()) {
                if (member.getDeveloper() != null) {
                    response.memberIds.add(member.getDeveloper().getId());
                }
            }
        }

        if (project.getSkills() != null) {
            response.skills.addAll(project.getSkills());
        }

        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                response.skillIds.add(skill.getId());
                response.skillNames.add(skill.getName());
            }
        }
        return response;
    }

    public Long getProjectId() { return projectId; }
    public String getProjectTitle() { return projectTitle; }
    public String getProjectDescription() { return projectDescription; }
    public String getGitHubUrl() { return gitHubUrl; }
    public LocalDateTime getProjectCreatedAt() { return projectCreatedAt; }
    public Long getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public List<Long> getMemberIds() { return memberIds; }
    public List<String> getSkills() { return skills; }
    public List<Long> getSkillIds() { return skillIds; }
    public List<String> getSkillNames() { return skillNames; }
}
