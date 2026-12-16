
package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.deploy.DeployResponse;
import com.lovable.lovable_ai.dto.project.ProjectSummaryResponse;
import com.lovable.lovable_ai.dto.project.ProjectRequest;
import com.lovable.lovable_ai.dto.project.ProjectResponse;
import com.lovable.lovable_ai.service.DeployService;
import com.lovable.lovable_ai.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Validated
@Tag(
        name = "Projects",
        description = "APIs for creating, retrieving, updating, deleting, and deploying user projects."
)
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    ProjectService projectService;
    DeployService deployService;

    @Operation(
            summary = "Get all user projects",
            description = "Retrieves all projects belonging to the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projects retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>> getMyProjects() {

        log.debug("Fetching projects for authenticated user");

        List<ProjectSummaryResponse> projects = projectService.getUserProjects();

        log.debug("Successfully retrieved {} projects", projects.size());

        return ResponseEntity.ok(projects);
    }

    @Operation(
            summary = "Create a new project",
            description = "Creates a new project for the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Project created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid project details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Project creation limit exceeded")
    })
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @RequestBody @Valid ProjectRequest request
    ) {

        log.info("Creating a new project");

        ProjectResponse response = projectService.createProject(request);

        log.info("Project created successfully: {}", response.id());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Update an existing project",
            description = "Updates the details of a project owned by or accessible to the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Project updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid project details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable UUID id,
            @RequestBody @Valid ProjectRequest request
    ) {

        log.info("Updating project: {}", id);

        ProjectResponse response = projectService.updateProject(id, request);

        log.info("Project updated successfully: {}", id);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Delete a project",
            description = "Performs a soft deletion of the specified project."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Project deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable UUID id
    ) {

        log.info("Soft deleting project: {}", id);

        projectService.softDelete(id);

        log.info("Project soft deleted successfully: {}", id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Deploy a project",
            description = "Deploys the specified project and returns its preview URL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Project deployed successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Deployment limit exceeded or access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Project deployment failed")
    })
    @PostMapping("/{id}/deploy")
    public ResponseEntity<DeployResponse> deployProject(
            @PathVariable UUID id
    ) {

        log.info("Starting deployment for project: {}", id);

        DeployResponse response = deployService.deploy(id);

        log.info("Project deployment completed successfully: {}", id);

        return ResponseEntity.ok(response);
    }
}
