package com.lovable.distrubuted_lovable.workspace_service.controllers;

import com.lovable.distrubuted_lovable.common_lib.dto.FileTreeDto;
import com.lovable.distrubuted_lovable.common_lib.enums.ProjectPermission;
import com.lovable.distrubuted_lovable.workspace_service.service.ProjectFileService;
import com.lovable.distrubuted_lovable.workspace_service.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/")
@RequiredArgsConstructor
public class internalWorkpaceController {
    private final ProjectService projectService;
    private final ProjectFileService projectFileService;

    @GetMapping("projects/{projectId}/files/trees")
    FileTreeDto getFileTree(@PathVariable("projectId")long projectId){
            return projectFileService.getFileTree(projectId);
    }

    @GetMapping("/internal/v1/projects/{projectId}/files/content")
    String getFileContent(@PathVariable("projectId") Long projectId, @RequestParam("path")String path){
            return projectFileService.getFileContent(projectId,path);
    }

    @GetMapping("/projects/{projectId}/permissions/check")
    boolean checkPermission(@PathVariable  Long projectId,@RequestParam ProjectPermission projectPermission){

        return projectService.hasPermission(projectId,projectPermission);

    }
}
