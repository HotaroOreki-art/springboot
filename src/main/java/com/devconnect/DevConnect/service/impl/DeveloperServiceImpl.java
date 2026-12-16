package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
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
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developerRepository.findAll()) {
            responses.add(DeveloperResponse.from(developer));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
        return DeveloperResponse.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developerRepository.getDeveloperBySkill(skill)) {
            responses.add(DeveloperResponse.from(developer));
        }
        return responses;
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.findByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already in use");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        }
        developer.setSkills(loadSkills(request.getSkillIds()));

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        requireText(request.getName(), "name");
        requireText(request.getEmail(), "email");
        requireText(request.getPhoneNumber(), "phoneNumber");
        requireText(request.getBio(), "bio");
        checkEmailAndPhone(developer, request.getEmail(), request.getPhoneNumber());

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience() == null
                ? null
                : request.getYearsOfExperience().doubleValue());
        replaceSkills(developer, request.getSkillIds());

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        if (request.hasName()) {
            requireText(request.getName(), "name");
            developer.setName(request.getName());
        }
        if (request.hasEmail()) {
            requireText(request.getEmail(), "email");
            checkEmailAndPhone(developer, request.getEmail(), developer.getPhoneNumber());
            developer.setEmail(request.getEmail());
        }
        if (request.hasPhoneNumber()) {
            requireText(request.getPhoneNumber(), "phoneNumber");
            checkEmailAndPhone(developer, developer.getEmail(), request.getPhoneNumber());
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.hasBio()) {
            requireText(request.getBio(), "bio");
            developer.setBio(request.getBio());
        }
        if (request.hasCity()) {
            developer.setCity(request.getCity());
        }
        if (request.hasGithubUrl()) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.hasLinkedInUrl()) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.hasYearsOfExperience()) {
            developer.setYearsOfExperience(request.getYearsOfExperience() == null
                    ? null
                    : request.getYearsOfExperience().doubleValue());
        }
        if (request.hasSkillIds()) {
            replaceSkills(developer, request.getSkillIds());
        }

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    private void checkEmailAndPhone(Developer current, String email, String phoneNumber) {
        developerRepository.findByEmail(email).ifPresent(other -> {
            if (!other.getId().equals(current.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
            }
        });
        developerRepository.findByPhoneNumber(phoneNumber).ifPresent(other -> {
            if (!other.getId().equals(current.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use");
            }
        });
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
    }

    private void replaceSkills(Developer developer, List<Long> skillIds) {
        developer.getSkills().clear();
        developer.getSkills().addAll(loadSkills(skillIds));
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
}
