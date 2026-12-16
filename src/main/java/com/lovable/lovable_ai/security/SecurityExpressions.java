package com.lovable.lovable_ai.security;

import com.lovable.lovable_ai.constants.ProjectPermission;
import com.lovable.lovable_ai.repository.ProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Provides custom security expressions for project-level authorization.
 *
 * These methods can be used with Spring Security annotations such as
 * @PreAuthorize to enforce project membership and permission checks.
 */
@Component("security")
@RequiredArgsConstructor
public class SecurityExpressions {

    private final ProjectMemberRepository projectMemberRepository;
    private final AuthUtil authUtil;

    /**
     * Checks whether the current user can view a project.
     *
     * @param projectId project identifier
     * @return true if the user has VIEW permission
     */
    public boolean canViewProject(UUID projectId) {
        return hasPermission(projectId, ProjectPermission.VIEW);
    }

    /**
     * Checks whether the current user can edit a project.
     *
     * @param projectId project identifier
     * @return true if the user has EDIT permission
     */
    public boolean canEditProject(UUID projectId) {
        return hasPermission(projectId, ProjectPermission.EDIT);
    }

    /**
     * Checks whether the current user can delete a project.
     *
     * @param projectId project identifier
     * @return true if the user has DELETE permission
     */
    public boolean canDeleteProject(UUID projectId) {
        return hasPermission(projectId, ProjectPermission.DELETE);
    }

    /**
     * Checks whether the current user can view project members.
     *
     * @param projectId project identifier
     * @return true if the user has VIEW_MEMBERS permission
     */
    public boolean canViewMembers(UUID projectId) {
        return hasPermission(projectId, ProjectPermission.VIEW_MEMBERS);
    }

    /**
     * Checks whether the current user can manage project members.
     *
     * @param projectId project identifier
     * @return true if the user has MANAGE_MEMBERS permission
     */
    public boolean canManageMembers(UUID projectId) {
        return hasPermission(projectId, ProjectPermission.MANAGE_MEMBERS);
    }

    /**
     * Checks whether the authenticated user has a specific permission
     * for the requested project.
     *
     * @param projectId project identifier
     * @param permission required project permission
     * @return true if the permission exists, otherwise false
     */
    private boolean hasPermission(
            UUID projectId,
            ProjectPermission permission
    ) {

        if (projectId == null || permission == null) {
            return false;
        }

        UUID userId = authUtil.getCurrentUserId();

        return projectMemberRepository
                .findRoleByProjectIdAndUserId(projectId, userId)
                .map(role -> role.getPermissions().contains(permission))
                .orElse(false);
    }
}