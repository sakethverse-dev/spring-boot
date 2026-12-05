package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;

public interface DeveloperService {

    List<Developer> getAllDevelopers();

    Developer getDeveloperById(Long developerId);

    List<Developer> getDevelopersBySkill(String skill);

    Developer createDeveloper(Developer newDeveloper);

    Developer getDeveloperByEmail(String email);

    Developer getDeveloperByPhone(String phoneNo);

}
