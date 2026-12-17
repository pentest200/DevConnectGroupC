package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    // ─── Read operations ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developerRepository.findAll(Sort.by("id"))) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        String skillName = cleanText(skill, "skill", 255, true);
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developerRepository.getDeveloperBySkill(skillName)) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    // ─── Create ──────────────────────────────────────────────────

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw badRequest("Request body is required");
        }
        Developer developer = new Developer();
        fillAllFields(developer, null,
                request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio(),
                request.getYearsOfExperience(), request.getCity(), request.getGithubUrl(),
                request.getLinkedInUrl(), request.getSkills());

        // id and createdAt are never taken from the request: JPA generates the id,
        // @PrePersist sets createdAt.
        return toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── PUT: full update ────────────────────────────────────────

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer developer = findOrThrow(id);
        if (request == null) {
            throw badRequest("Request body is required");
        }
        // Optional fields that are missing in a PUT are cleared (full replacement).
        fillAllFields(developer, id,
                request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio(),
                request.getYearsOfExperience(), request.getCity(), request.getGithubUrl(),
                request.getLinkedInUrl(), request.getSkills());

        developer.setUpdatedAt(LocalDateTime.now());
        return toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── PATCH: partial update ───────────────────────────────────

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findOrThrow(id);
        if (request == null) {
            throw badRequest("Request body is required");
        }

        // null (omitted or explicit null) = leave the field unchanged.
        String name = request.getName() == null ? null : cleanText(request.getName(), "name", 100, true);
        String email = request.getEmail() == null ? null : cleanText(request.getEmail(), "email", 255, true);
        String phone = request.getPhoneNumber() == null ? null : cleanText(request.getPhoneNumber(), "phoneNumber", 255, true);
        String bio = request.getBio() == null ? null : cleanText(request.getBio(), "bio", 1000, true);
        if (request.getYearsOfExperience() != null) {
            checkYears(request.getYearsOfExperience());
        }

        checkDuplicates(email, phone, id);

        if (name != null) {
            developer.setName(name);
        }
        if (email != null) {
            developer.setEmail(email);
        }
        if (phone != null) {
            developer.setPhoneNumber(phone);
        }
        if (bio != null) {
            developer.setBio(bio);
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        // Optional text fields: "" clears the value, null leaves it unchanged.
        if (request.getCity() != null) {
            developer.setCity(cleanText(request.getCity(), "city", 255, false));
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(cleanText(request.getGithubUrl(), "githubUrl", 255, false));
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(cleanText(request.getLinkedInUrl(), "linkedInUrl", 255, false));
        }
        // skills: when sent, replaces the whole list.
        if (request.getSkills() != null) {
            developer.setSkills(resolveSkills(request.getSkills()));
        }

        developer.setUpdatedAt(LocalDateTime.now());
        return toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer findOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id " + id));
    }

    /**
     * Validates and applies every editable field (used by POST and PUT).
     * selfId is the id of the developer being updated (null when creating) so that
     * a developer is not reported as a duplicate of itself.
     */
    private void fillAllFields(Developer developer, Long selfId,
                               String name, String email, String phoneNumber, String bio,
                               Double years, String city, String githubUrl, String linkedInUrl,
                               List<String> skills) {
        String cleanName = cleanText(name, "name", 100, true);
        String cleanEmail = cleanText(email, "email", 255, true);
        String cleanPhone = cleanText(phoneNumber, "phoneNumber", 255, true);
        String cleanBio = cleanText(bio, "bio", 1000, true);
        if (years == null) {
            throw badRequest("yearsOfExperience is required");
        }
        checkYears(years);
        String cleanCity = cleanText(city, "city", 255, false);
        String cleanGithub = cleanText(githubUrl, "githubUrl", 255, false);
        String cleanLinkedIn = cleanText(linkedInUrl, "linkedInUrl", 255, false);

        checkDuplicates(cleanEmail, cleanPhone, selfId);
        List<Skill> resolvedSkills = resolveSkills(skills);

        developer.setName(cleanName);
        developer.setEmail(cleanEmail);
        developer.setPhoneNumber(cleanPhone);
        developer.setBio(cleanBio);
        developer.setYearsOfExperience(years);
        developer.setCity(cleanCity);
        developer.setGithubInURL(cleanGithub);
        developer.setLinkedInURL(cleanLinkedIn);
        developer.setSkills(resolvedSkills);
    }

    /** Email and phone number must be unique. Throws 409 if another developer already has them. */
    private void checkDuplicates(String email, String phoneNumber, Long selfId) {
        if (email != null) {
            Optional<Developer> existing = developerRepository.findByEmail(email);
            if (existing.isPresent() && !existing.get().getId().equals(selfId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A developer with email '" + email + "' already exists");
            }
        }
        if (phoneNumber != null) {
            Optional<Developer> existing = developerRepository.findByPhoneNumber(phoneNumber);
            if (existing.isPresent() && !existing.get().getId().equals(selfId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A developer with phone number '" + phoneNumber + "' already exists");
            }
        }
    }

    /**
     * Turns skill names into Skill entities. Existing skills (case-insensitive) are re-used,
     * unknown names are saved as new rows. Duplicate names in the request are ignored.
     */
    private List<Skill> resolveSkills(List<String> names) {
        List<Skill> result = new ArrayList<>();
        if (names == null) {
            return result;
        }
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String name : names) {
            String clean = cleanText(name, "skills (each skill name)", 255, true);
            uniqueNames.putIfAbsent(clean.toLowerCase(), clean);
        }
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            result.add(skill);
        }
        return result;
    }

    private void checkYears(Double years) {
        if (years < 0 || years > 60) {
            throw badRequest("yearsOfExperience must be between 0 and 60");
        }
    }

    /**
     * Trims a text value. Required values must not be null/blank; optional blank values become null.
     * Values longer than the column length are rejected with 400 instead of failing in the database.
     */
    private String cleanText(String value, String field, int maxLength, boolean required) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            if (required) {
                throw badRequest(field + " is required and must not be blank");
            }
            return null;
        }
        if (trimmed.length() > maxLength) {
            throw badRequest(field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    /** Entity -> response DTO (skills become plain names, no entity graph is exposed). */
    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCity(developer.getCity());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        List<String> skillNames = new ArrayList<>();
        for (Skill skill : developer.getSkills()) {
            skillNames.add(skill.getName());
        }
        response.setSkills(skillNames);
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }
}
