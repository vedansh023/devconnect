package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperReplaceRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.findBySkillIgnoreCase(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponse createDeveloper(DeveloperCreateRequest request) {
        if (request.getEmail() != null && developerRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email already exists");
        }
        if (request.getPhoneNumber() != null && developerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this phone number already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setSkills(request.getSkills());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, DeveloperReplaceRequest request) {
        Developer existing = developerRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        if (request.getEmail() != null) {
            developerRepository.findByEmail(request.getEmail())
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use by another developer");
                    });
        }
        if (request.getPhoneNumber() != null) {
            developerRepository.findByPhoneNumber(request.getPhoneNumber())
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use by another developer");
                    });
        }

        existing.setName(request.getName());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setEmail(request.getEmail());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setSkills(request.getSkills());
        existing.setLinkedInURL(request.getLinkedInURL());
        existing.setGithubInURL(request.getGithubInURL());
        existing.setYearsOfExperience(request.getYearsOfExperience());

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request) {
        Developer existing = developerRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        if (request.getEmail() != null) {
            developerRepository.findByEmail(request.getEmail())
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use by another developer");
                    });
            existing.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            developerRepository.findByPhoneNumber(request.getPhoneNumber())
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use by another developer");
                    });
            existing.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getBio() != null) {
            existing.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getSkills() != null) {
            existing.setSkills(request.getSkills());
        }
        if (request.getLinkedInURL() != null) {
            existing.setLinkedInURL(request.getLinkedInURL());
        }
        if (request.getGithubInURL() != null) {
            existing.setGithubInURL(request.getGithubInURL());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(developer.getSkills() != null ? new ArrayList<>(developer.getSkills()) : new ArrayList<>());
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }
}
