package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectReplaceRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findBySkillIgnoreCase(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        return projectRepository.findByProjectOwnerId(developerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ProjectResponse createProject(ProjectCreateRequest request) {
        validateOwnerExists(request.getProjectOwnerId());
        validateMembersExist(request.getMemberIds());

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        project.setProjectOwnerId(request.getProjectOwnerId());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setMemberIds(request.getMemberIds() != null ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>());

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ProjectReplaceRequest request) {
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }

        validateOwnerExists(request.getProjectOwnerId());
        validateMembersExist(request.getMemberIds());

        existing.setProjectTitle(request.getProjectTitle());
        existing.setProjectDescription(request.getProjectDescription());
        existing.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        existing.setProjectOwnerId(request.getProjectOwnerId());
        existing.setGitHubUrl(request.getGitHubUrl());
        existing.setMemberIds(request.getMemberIds() != null ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>());

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, ProjectPatchRequest request) {
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }

        if (request.getProjectOwnerId() != null) {
            validateOwnerExists(request.getProjectOwnerId());
            existing.setProjectOwnerId(request.getProjectOwnerId());
        }
        if (request.getMemberIds() != null) {
            validateMembersExist(request.getMemberIds());
            existing.setMemberIds(new ArrayList<>(request.getMemberIds()));
        }
        if (request.getProjectTitle() != null) {
            existing.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            existing.setProjectDescription(request.getProjectDescription());
        }
        if (request.getSkills() != null) {
            existing.setSkills(new ArrayList<>(request.getSkills()));
        }
        if (request.getGitHubUrl() != null) {
            existing.setGitHubUrl(request.getGitHubUrl());
        }

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    private void validateOwnerExists(Long ownerId) {
        if (ownerId == null || !developerRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project owner developer not found: " + ownerId);
        }
    }

    private void validateMembersExist(List<Long> memberIds) {
        if (memberIds == null) {
            return;
        }
        for (Long memberId : memberIds) {
            if (memberId == null || !developerRepository.existsById(memberId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Member developer not found: " + memberId);
            }
        }
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(project.getSkills() != null ? new ArrayList<>(project.getSkills()) : new ArrayList<>());
        response.setProjectOwnerId(project.getProjectOwnerId());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setMemberIds(project.getMemberIds() != null ? new ArrayList<>(project.getMemberIds()) : new ArrayList<>());
        return response;
    }
}
