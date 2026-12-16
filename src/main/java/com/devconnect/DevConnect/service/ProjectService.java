package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectReplaceRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectResponse> getProjectBySkill(String skill);

    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(ProjectCreateRequest request);

    ProjectResponse replaceProject(Long projectId, ProjectReplaceRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest request);
}
