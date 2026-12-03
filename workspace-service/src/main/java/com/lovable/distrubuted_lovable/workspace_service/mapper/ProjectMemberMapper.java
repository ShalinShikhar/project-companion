package com.lovable.distrubuted_lovable.workspace_service.mapper;


import com.lovable.distrubuted_lovable.workspace_service.dto.members.MemberResponse;
import com.lovable.distrubuted_lovable.workspace_service.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {



    @Mapping(target = "userId",source="id.userId")
    MemberResponse toProjectMemberResponseFromMember(ProjectMember projectMember);
}
