package com.lovable.distrubuted_lovable.workspace_service.service;



import com.lovable.distrubuted_lovable.workspace_service.dto.members.InviteMemberRequest;
import com.lovable.distrubuted_lovable.workspace_service.dto.members.MemberResponse;
import com.lovable.distrubuted_lovable.workspace_service.dto.members.updateRoleRequest;

import java.util.List;

public interface ProjectMemberService {
    List<MemberResponse> getProjectMembers(Long projectId);

    MemberResponse inviteMember(Long projectId, InviteMemberRequest request);

    MemberResponse updateMemberRole(Long projectId, Long memberId, updateRoleRequest request);

    void removeProjectMember(Long projectId, Long memberId);
}
