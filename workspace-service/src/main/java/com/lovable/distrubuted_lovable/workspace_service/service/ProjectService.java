package com.lovable.distrubuted_lovable.workspace_service.service;



import com.lovable.distrubuted_lovable.common_lib.enums.ProjectPermission;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.ProjectRequest;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.ProjectResponse;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.ProjectSummaryResponse;

import java.util.List;



public interface ProjectService {


    List<ProjectSummaryResponse> getUserProjects();

    ProjectSummaryResponse getUserProjectById(Long id);

    ProjectResponse updateProject(long id, ProjectRequest request);

    void softDelete(Long id);

    ProjectResponse createProject(ProjectRequest request);

    boolean hasPermission(Long projectId, ProjectPermission projectPermission);
}
