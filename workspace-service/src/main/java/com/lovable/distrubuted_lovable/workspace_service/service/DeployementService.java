package com.lovable.distrubuted_lovable.workspace_service.service;


import com.lovable.distrubuted_lovable.workspace_service.dto.deploy.DeployResponse;

public interface DeployementService {
        DeployResponse deploy(Long projectId);
}
