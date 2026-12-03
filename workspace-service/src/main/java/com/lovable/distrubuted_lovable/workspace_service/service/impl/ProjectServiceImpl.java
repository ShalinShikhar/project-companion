package com.lovable.distrubuted_lovable.workspace_service.service.impl;


import com.lovable.distrubuted_lovable.common_lib.dto.PlanDto;
import com.lovable.distrubuted_lovable.common_lib.enums.ProjectPermission;
import com.lovable.distrubuted_lovable.common_lib.enums.ProjectRole;
import com.lovable.distrubuted_lovable.common_lib.error.BadRequestException;
import com.lovable.distrubuted_lovable.common_lib.error.ResourceNotFoundException;
import com.lovable.distrubuted_lovable.common_lib.security.AuthUtil;
import com.lovable.distrubuted_lovable.workspace_service.client.AccountClient;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.ProjectRequest;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.ProjectResponse;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.ProjectSummaryResponse;
import com.lovable.distrubuted_lovable.workspace_service.entity.Project;
import com.lovable.distrubuted_lovable.workspace_service.entity.ProjectMember;
import com.lovable.distrubuted_lovable.workspace_service.entity.ProjectMemberId;
import com.lovable.distrubuted_lovable.workspace_service.mapper.ProjectMapper;
import com.lovable.distrubuted_lovable.workspace_service.repository.ProjectMemberRepository;
import com.lovable.distrubuted_lovable.workspace_service.repository.ProjectRepository;
import com.lovable.distrubuted_lovable.workspace_service.security.SecurityExpressions;
import com.lovable.distrubuted_lovable.workspace_service.service.ProjectService;
import com.lovable.distrubuted_lovable.workspace_service.service.ProjectTemplateService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
@Transactional
public class ProjectServiceImpl implements ProjectService {

    ProjectRepository projectRepository;
    ProjectMapper projectMapper;
    ProjectMemberRepository projectMemberRepository;
    AuthUtil authUtil;
//    SubscriptionService subscriptionService;
    ProjectTemplateService projectTemplateService;
    AccountClient accountClient;
    SecurityExpressions securityExpressions;

    @Override
    public List<ProjectSummaryResponse> getUserProjects() {
//            return projectRepository.findAllAccessibleByUser(userId).stream().map(projectMapper::toProjectSummaryResponse).collect(Collectors.toList());
       Long userId= authUtil.getCurrentUserId();
       var projectWithRole=projectRepository.findAllAccessibleByUser(userId);

        return projectWithRole.stream().map(p->projectMapper.toProjectSummaryResponse(p.getProject(),p.getRole())).toList();

    }

    @Override
    @PreAuthorize("@security.canViewProject(#id)")
    public ProjectSummaryResponse getUserProjectById(Long id) {
        Long userId= authUtil.getCurrentUserId();
        var projectWithRole=projectRepository.findAccessibleProjectByIdWithRole(id,userId).orElseThrow(()->new BadRequestException("project not found"));
        return projectMapper.toProjectSummaryResponse(projectWithRole.getProject(),projectWithRole.getRole());
    }

    @Override
    @PreAuthorize("@security.canEditProject(#id)")
    public ProjectResponse updateProject(long id, ProjectRequest request) {
        Long userId= authUtil.getCurrentUserId();
        Project project=getAccessibleProjectById(id,userId);;

        project.setName(request.name());
        project=projectRepository.save(project);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    @PreAuthorize("@security.canDeleteProject(#id)")
    public void softDelete(Long id ){
        Long userId= authUtil.getCurrentUserId();
        Project project=getAccessibleProjectById(id,userId);

            project.setDeletedAt(Instant.now());
            projectRepository.save(project);
    }

    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        if(!canCreateNewProject())
        {
            throw new BadRequestException("User can't create a new project with current plan upgrade plan now");
        }
        Long ownerUserId= authUtil.getCurrentUserId();
//        User owner=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User",userId.toString()));
//        User owner=userRepository.getReferenceById(userId);

        Project project=Project.builder().name(request.name()).isPublic(false).build();
        project = projectRepository.save(project);
        ProjectMemberId projectMemberId=new ProjectMemberId(project.getId(),ownerUserId);
        ProjectMember projectMember=ProjectMember.builder().projectRole(ProjectRole.OWNER).acceptedAt(Instant.now()).invitedAt(Instant.now()).project(project).id(projectMemberId).build();
        projectMemberRepository.save(projectMember);
        project=projectRepository.save(project);
        projectTemplateService.initializeProjectFromTemplate(project.getId());
        return projectMapper.toProjectResponse(project);
    }

    @Override
    public boolean hasPermission(Long projectId, ProjectPermission projectPermission) {
        return securityExpressions.hasPermission(projectId,projectPermission);
    }

    private boolean canCreateNewProject() {
        Long userId=authUtil.getCurrentUserId();
        if(userId==null)
        {
            return false;
        }
        PlanDto plan=accountClient.getCurrentSubscribedPlanByUser();
        int maxAllowed= plan.maxProjects();
        int ownedCount=projectMemberRepository.countProjectOwnedByUser(userId);
        return ownedCount<maxAllowed;
    }

    //Internal function
    public Project getAccessibleProjectById(Long projectId,Long userId)
    {
        return projectRepository.findAccessibleProjectById(projectId,userId).orElseThrow(()->new ResourceNotFoundException("Project",projectId.toString()));
    }
}
