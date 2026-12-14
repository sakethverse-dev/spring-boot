package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        List<Developer> developers = developerRepository.findAll();
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        List<Developer> developers = developerRepository.getDeveloperBySkill(skill);
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequestDTO dto) {
        if (developerRepository.existsByEmailOrPhoneNumber(dto.getEmail(), dto.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(dto.getName());
        newDeveloper.setEmail(dto.getEmail());
        newDeveloper.setPhoneNumber(dto.getPhoneNumber());
        newDeveloper.setBio(dto.getBio());
        newDeveloper.setGitHubURL(dto.getGithubUrl());
        newDeveloper.setLinkedInURL(dto.getLinkedInUrl());
        newDeveloper.setYearsOfExperience(dto.getYearsOfExperience());
        newDeveloper.setSkills(resolveSkills(dto.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return toResponse(savedDeveloper);
    }

    @Override
    public boolean developerExists(Long developerId) {
        return developerRepository.existsById(developerId);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Optional<Developer> existingOptional = developerRepository.findById(developerId);
        if (existingOptional.isEmpty()) {
            return null;
        }

        if (developerRepository.existsByEmailAndDeveloperIdNot(dto.getEmail(), developerId) ||
                developerRepository.existsByPhoneNumberAndDeveloperIdNot(dto.getPhoneNumber(), developerId)) {
            return null;
        }

        Developer existing = existingOptional.get();
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setBio(dto.getBio());
        existing.setGitHubURL(dto.getGithubUrl());
        existing.setLinkedInURL(dto.getLinkedInUrl());
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        existing.setSkills(resolveSkills(dto.getSkills()));

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse patchDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Optional<Developer> existingOptional = developerRepository.findById(developerId);
        if (existingOptional.isEmpty()) {
            return null;
        }

        if (dto.getEmail() != null &&
                developerRepository.existsByEmailAndDeveloperIdNot(dto.getEmail(), developerId)) {
            return null;
        }
        if (dto.getPhoneNumber() != null &&
                developerRepository.existsByPhoneNumberAndDeveloperIdNot(dto.getPhoneNumber(), developerId)) {
            return null;
        }

        Developer existing = existingOptional.get();
        if (dto.getName() != null) {
            existing.setName(dto.getName());
        }
        if (dto.getEmail() != null) {
            existing.setEmail(dto.getEmail());
        }
        if (dto.getPhoneNumber() != null) {
            existing.setPhoneNumber(dto.getPhoneNumber());
        }
        if (dto.getBio() != null) {
            existing.setBio(dto.getBio());
        }
        if (dto.getGithubUrl() != null) {
            existing.setGitHubURL(dto.getGithubUrl());
        }
        if (dto.getLinkedInUrl() != null) {
            existing.setLinkedInURL(dto.getLinkedInUrl());
        }
        if (dto.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.getSkills() != null) {
            existing.setSkills(resolveSkills(dto.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> resolved = new ArrayList<>();
        if (skillNames == null) {
            return resolved;
        }
        for (String skillName : skillNames) {
            if (skillName == null || skillName.isBlank()) {
                continue;
            }
            String trimmed = skillName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            resolved.add(skill);
        }
        return resolved;
    }

    private DeveloperResponse toResponse(Developer developer) {
        List<String> skillNames = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skillNames.add(skill.getName());
            }
        }
        return new DeveloperResponse(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getGitHubURL(),
                developer.getLinkedInURL(),
                developer.getYearsOfExperience(),
                skillNames,
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

}
