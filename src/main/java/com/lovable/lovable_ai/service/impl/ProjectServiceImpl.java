
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.constants.ProjectRole;
import com.lovable.lovable_ai.dto.project.ProjectRequest;
import com.lovable.lovable_ai.dto.project.ProjectResponse;
import com.lovable.lovable_ai.dto.project.ProjectSummaryResponse;
import com.lovable.lovable_ai.entity.Project;
import com.lovable.lovable_ai.entity.ProjectMember;
import com.lovable.lovable_ai.entity.ProjectMemberId;
import com.lovable.lovable_ai.entity.User;
import com.lovable.lovable_ai.exception.BadRequestException;
import com.lovable.lovable_ai.exception.ResourceNotFoundException;
import com.lovable.lovable_ai.mapper.ProjectMapper;
import com.lovable.lovable_ai.repository.ProjectMemberRepository;
import com.lovable.lovable_ai.repository.ProjectRepository;
import com.lovable.lovable_ai.repository.UserRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.ProjectService;
import com.lovable.lovable_ai.service.ProjectTemplateService;
import com.lovable.lovable_ai.service.SubscriptionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Handles project lifecycle operations, including creation,
 * retrieval, updates, and soft deletion.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Slf4j
@Transactional
public class ProjectServiceImpl implements ProjectService {

    ProjectRepository projectRepository;
    UserRepository userRepository;
    ProjectMapper projectMapper;
    ProjectMemberRepository projectMemberRepository;
    AuthUtil authUtil;
    SubscriptionService subscriptionService;
    ProjectTemplateService projectTemplateService;

    /**
     * Creates a project, assigns its creator as owner,
     * and initializes the project from the default template.
     *
     * @param request project creation details
     * @return created project response
     */
    @Override
    public ProjectResponse createProject(ProjectRequest request) {

        UUID userId = authUtil.getCurrentUserId();

        log.info("Project creation requested by user: {}", userId);

        // Check the user's subscription project limit.
        if (!subscriptionService.canCreateNewProject()) {

            log.warn(
                    "Project creation rejected due to subscription limit. User: {}",
                    userId
            );

            throw new BadRequestException(
                    "You have reached your project limit. Please upgrade your plan."
            );
        }

        // Retrieve the project owner.
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User",
                        userId.toString()
                ));

        // Create the project.
        Project project = Project.builder()
                .name(request.name())
                .isPublic(false)
                .build();

        project = projectRepository.save(project);

        // Assign the creator as the project owner.
        Instant now = Instant.now();

        ProjectMemberId memberId = new ProjectMemberId(
                project.getId(),
                owner.getId()
        );

        ProjectMember ownerMembership = ProjectMember.builder()
                .id(memberId)
                .projectRole(ProjectRole.OWNER)
                .user(owner)
                .project(project)
                .invitedAt(now)
                .acceptedAt(now)
                .invitedBy(owner.getUsername())
                .build();

        projectMemberRepository.save(ownerMembership);

        // Initialize project files from the default template.
        projectTemplateService.initializeProjectFromTemplate(
                project.getId()
        );

        log.info(
                "Project created successfully. Project: {}, Owner: {}",
                project.getId(),
                userId
        );

        return projectMapper.toProjectResponse(project);
    }

    /**
     * Retrieves all projects accessible to the authenticated user.
     *
     * @return list of project summaries with membership roles
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getUserProjects() {

        UUID userId = authUtil.getCurrentUserId();

        log.debug("Fetching projects for user: {}", userId);

        var projects = projectRepository.findAllAccessibleByUser(userId);

        List<ProjectSummaryResponse> responses = projects.stream()
                .map(projectWithRole ->
                        projectMapper.toProjectSummaryResponse(
                                projectWithRole.getProject(),
                                projectWithRole.getRole()
                        )
                )
                .toList();

        log.debug(
                "Retrieved {} projects for user: {}",
                responses.size(),
                userId
        );

        return responses;
    }

    /**
     * Retrieves a project accessible to the authenticated user.
     */
    @Override
    @PreAuthorize("@security.canViewProject(#projectId)")
    @Transactional(readOnly = true)
    public ProjectSummaryResponse getUserProjectById(UUID projectId) {

        UUID userId = authUtil.getCurrentUserId();

        var projectWithRole = projectRepository
                .findAccessibleProjectByIdWithRole(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project",
                        projectId.toString()
                ));

        log.debug(
                "Retrieved project details. Project: {}, User: {}",
                projectId,
                userId
        );

        return projectMapper.toProjectSummaryResponse(
                projectWithRole.getProject(),
                projectWithRole.getRole()
        );
    }

    /**
     * Updates an existing project.
     *
     * Requires EDIT permission.
     */
    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public ProjectResponse updateProject(
            UUID projectId,
            ProjectRequest request
    ) {

        UUID userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId, userId);

        project.setName(request.name());

        Project updatedProject = projectRepository.save(project);

        log.info(
                "Project updated successfully. Project: {}, User: {}",
                projectId,
                userId
        );

        return projectMapper.toProjectResponse(updatedProject);
    }

    /**
     * Soft deletes a project by setting its deletion timestamp.
     *
     * Requires DELETE permission.
     */
    @Override
    @PreAuthorize("@security.canDeleteProject(#projectId)")
    public void softDelete(UUID projectId) {

        UUID userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId, userId);

        if (project.getDeletedAt() != null) {
            throw new BadRequestException(
                    "Project has already been deleted"
            );
        }

        project.setDeletedAt(Instant.now());

        projectRepository.save(project);

        log.info(
                "Project soft-deleted successfully. Project: {}, User: {}",
                projectId,
                userId
        );
    }

    /**
     * Retrieves a project accessible to the specified user.
     */
    private Project getAccessibleProjectById(
            UUID projectId,
            UUID userId
    ) {

        return projectRepository
                .findAccessibleProjectById(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project",
                        projectId.toString()
                ));
    }
}
