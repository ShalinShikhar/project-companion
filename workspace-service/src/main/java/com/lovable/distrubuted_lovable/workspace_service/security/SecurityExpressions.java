package com.lovable.distrubuted_lovable.workspace_service.security;

import com.lovable.distrubuted_lovable.common_lib.enums.ProjectPermission;
import com.lovable.distrubuted_lovable.common_lib.security.AuthUtil;
import com.lovable.distrubuted_lovable.workspace_service.repository.ProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.lovable.distrubuted_lovable.common_lib.enums.ProjectPermission.*;


@Component("security")
@RequiredArgsConstructor
public class SecurityExpressions {

    private final ProjectMemberRepository projectMemberRepository;
    private final AuthUtil authUtil;

    public boolean hasPermission(Long projectId, ProjectPermission projectPermission)
    {
        Long userId=authUtil.getCurrentUserId();
        return projectMemberRepository.findRoleByProjectIdAndUserId(projectId,userId).map(role->role.getPermissions().contains(projectPermission)).orElse(false);
    }
    public boolean canViewProject(Long projectId)
    {
        return hasPermission(projectId,VIEW);
    }

    public boolean canEditProject(Long projectId)
    {
        return hasPermission(projectId,EDIT);
    }

    public boolean canDeleteProject(Long projectId)
    {
        return hasPermission(projectId,DELETE);
    }
    public boolean canViewMembers(Long projectId)
    {
        return hasPermission(projectId,VIEW_MEMBERS);
    }
    public boolean canManageMembers(Long projectId)
    {
        return hasPermission(projectId,MANAGE_MEMBER);
    }

}
