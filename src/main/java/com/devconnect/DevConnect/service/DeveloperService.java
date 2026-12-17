package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    /*
    Retrieves all the developer profiles
     */
    List<DeveloperResponse> getAllDevelopers();

    /*
    Retrieves a developer profile by ID (empty if the ID does not exist)
     */
    Optional<DeveloperResponse> getDeveloperById(Long id);

    /*
    Search developers by skill (case-insensitive exact match, empty list if none)
     */
    List<DeveloperResponse> getDeveloperBySkill(String skill);

    /*
    Create a new Developer Profile (409 if email/phone already used)
     */
    DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    /*
    Update the complete Developer Profile (404 if missing, 409 on duplicate email/phone)
     */
    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    /*
    Partially update a developer profile (404 if missing, 409 on duplicate email/phone)
     */
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);

}
