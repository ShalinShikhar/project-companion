package com.lovable.distrubuted_lovable.workspace_service.controllers;

import com.lovable.distrubuted_lovable.common_lib.dto.FileTreeDto;
import com.lovable.distrubuted_lovable.workspace_service.dto.project.FileContentResponse;
import com.lovable.distrubuted_lovable.workspace_service.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects/{projectId}/files")
@RequiredArgsConstructor
public class FileController {
    private final ProjectFileService projectFileService;



    @GetMapping
    public ResponseEntity<FileTreeDto> getFileTree(@PathVariable Long projectId)
    {

        return ResponseEntity.ok(projectFileService.getFileTree(projectId));
    }

    @GetMapping("/content")
    public ResponseEntity<String> getFile(@PathVariable Long projectId, @RequestParam String path)
    {
            Long userId=1L;
            return ResponseEntity.ok(projectFileService.getFileContent(projectId,path));
    }
}
