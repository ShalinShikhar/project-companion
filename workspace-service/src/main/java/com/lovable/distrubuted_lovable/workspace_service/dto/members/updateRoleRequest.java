package com.lovable.distrubuted_lovable.workspace_service.dto.members;


import com.lovable.distrubuted_lovable.common_lib.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record updateRoleRequest(
        @NotNull ProjectRole role
) {
}
