package com.lovable.lovable_ai.constants;

import lombok.Getter;

import java.util.Set;

import static com.lovable.lovable_ai.constants.ProjectPermission.*;

/**
 * Defines the roles available for project members.
 *
 * Each role is associated with a predefined set of permissions
 * that determines the actions a member can perform.
 */
@Getter
public enum ProjectRole {

    /**
     * Can view, edit, and delete projects and view members.
     */
    EDITOR(VIEW, EDIT, DELETE, VIEW_MEMBERS),

    /**
     * Can only view projects and their members.
     */
    VIEWER(VIEW, VIEW_MEMBERS),

    /**
     * Has complete control over the project and its members.
     */
    OWNER(VIEW, EDIT, DELETE, MANAGE_MEMBERS, VIEW_MEMBERS);

    /**
     * Immutable set of permissions assigned to this role.
     */
    private final Set<ProjectPermission> permissions;

    /**
     * Initializes a role with its associated permissions.
     *
     * @param permissions permissions assigned to the role
     */
    ProjectRole(ProjectPermission... permissions) {
        this.permissions = Set.of(permissions);
    }
}