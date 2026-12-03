package com.lovable.distrubuted_lovable.workspace_service.dto.members;



import com.lovable.distrubuted_lovable.common_lib.enums.ProjectRole;

import java.time.Instant;

public record MemberResponse(
        Long userId,
        String username,
        String name,
        Instant invitedAt,
        ProjectRole projectRole
) {
}
