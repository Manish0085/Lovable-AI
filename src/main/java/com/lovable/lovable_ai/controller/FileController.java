
package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.project.file.FileContentResponse;
import com.lovable.lovable_ai.dto.project.file.FileNode;
import com.lovable.lovable_ai.service.ProjectFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects/{projectId}/files")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Validated
@Tag(
        name = "Project Files",
        description = "APIs for retrieving project file structures and individual file contents."
)
@SecurityRequirement(name = "bearerAuth")
public class FileController {

    ProjectFileService projectFileService;

    @Operation(
            summary = "Get project file tree",
            description = "Retrieves the complete file and directory structure of a specific project."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Project file tree retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "User does not have access to this project"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @GetMapping
    public ResponseEntity<List<FileNode>> getFileTree(
            @PathVariable UUID projectId
    ) {

        log.debug("Fetching file tree for project: {}", projectId);

        List<FileNode> fileTree = projectFileService.getFileTree(projectId);

        log.debug(
                "Successfully retrieved file tree for project: {}",
                projectId
        );

        return ResponseEntity.ok(fileTree);
    }

    @Operation(
            summary = "Get project file content",
            description = "Retrieves the content of a specific file within a project using its relative file path."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "File content retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file path"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "User does not have access to this project or file"),
            @ApiResponse(responseCode = "404", description = "Project or file not found")
    })
    @GetMapping("/{*path}")
    public ResponseEntity<FileContentResponse> getFile(
            @PathVariable UUID projectId,
            @PathVariable String path
    ) {

        log.debug(
                "Fetching file content for project: {}, path: {}",
                projectId,
                path
        );

        FileContentResponse response =
                projectFileService.getFileContent(projectId, path);

        log.debug(
                "Successfully retrieved file content for project: {}",
                projectId
        );

        return ResponseEntity.ok(response);
    }
}
