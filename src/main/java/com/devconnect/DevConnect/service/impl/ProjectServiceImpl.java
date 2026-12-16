package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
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
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projectRepository.findAll()) {
            responses.add(ProjectResponse.from(project));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return ProjectResponse.from(loadProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projectRepository.findBySkill(skill)) {
            responses.add(ProjectResponse.from(project));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projectRepository.findByDeveloperId(developerId)) {
            responses.add(ProjectResponse.from(project));
        }
        return responses;
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        requireText(request.getProjectTitle(), "projectTitle");
        requireText(request.getProjectDescription(), "projectDescription");
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(loadDeveloper(request.getOwnerId()));
        project.setSkills(request.getSkills() == null ? new ArrayList<>() : new ArrayList<>(request.getSkills()));
        project.setTechStack(loadSkills(request.getSkillIds()));
        project.setMembers(new ArrayList<>());
        replaceMembers(project, request.getMemberIds());

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        requireText(request.getProjectTitle(), "projectTitle");
        requireText(request.getProjectDescription(), "projectDescription");
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        Project project = loadProject(projectId);
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(loadDeveloper(request.getOwnerId()));
        replaceStringSkills(project, request.getSkills());
        replaceTechStack(project, request.getSkillIds());
        replaceMembers(project, request.getMemberIds());

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = loadProject(projectId);

        if (request.hasProjectTitle()) {
            requireText(request.getProjectTitle(), "projectTitle");
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.hasProjectDescription()) {
            requireText(request.getProjectDescription(), "projectDescription");
            project.setProjectDescription(request.getProjectDescription());
        }
        if (request.hasGitHubUrl()) {
            project.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.hasOwnerId()) {
            if (request.getOwnerId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
            }
            project.setProjectOwner(loadDeveloper(request.getOwnerId()));
        }
        if (request.hasSkills()) {
            replaceStringSkills(project, request.getSkills());
        }
        if (request.hasSkillIds()) {
            replaceTechStack(project, request.getSkillIds());
        }
        if (request.hasMemberIds()) {
            replaceMembers(project, request.getMemberIds());
        }

        return ProjectResponse.from(projectRepository.save(project));
    }

    private Project loadProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer loadDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void replaceStringSkills(Project project, List<String> skills) {
        if (project.getSkills() == null) {
            project.setSkills(new ArrayList<>());
        }
        project.getSkills().clear();
        if (skills != null) {
            project.getSkills().addAll(skills);
        }
    }

    private void replaceMembers(Project project, List<Long> memberIds) {
        project.getMembers().clear();
        if (project.getProjectId() != null) {
            projectRepository.flush();
        }
        if (memberIds == null) {
            return;
        }
        HashSet<Long> seen = new HashSet<>();
        for (Long memberId : memberIds) {
            if (memberId == null || !seen.add(memberId)) {
                continue;
            }
            if (project.getProjectOwner() != null && memberId.equals(project.getProjectOwner().getId())) {
                continue;
            }
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(loadDeveloper(memberId));
            member.setRole(ProjectMemberRole.MEMBER);
            project.getMembers().add(member);
        }
    }

    private void replaceTechStack(Project project, List<Long> skillIds) {
        project.getTechStack().clear();
        project.getTechStack().addAll(loadSkills(skillIds));
    }

    private List<Skill> loadSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Skill> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != new HashSet<>(skillIds).size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found");
        }
        return skills;
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
    }
}
