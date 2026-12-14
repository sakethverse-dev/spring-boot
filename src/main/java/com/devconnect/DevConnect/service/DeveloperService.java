package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    Optional<DeveloperResponse> getDeveloperById(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

    boolean developerExists(Long developerId);

    DeveloperResponse updateDeveloper(Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO);

    DeveloperResponse patchDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO);

}
