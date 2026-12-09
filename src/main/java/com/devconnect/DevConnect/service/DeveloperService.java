package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    List<Developer> getAllDevelopers();

    Optional<Developer> getDeveloperById(Long developerId);

    List<Developer> getDevelopersBySkill(String skill);

    Developer createDeveloper(Developer newDeveloper);

}
