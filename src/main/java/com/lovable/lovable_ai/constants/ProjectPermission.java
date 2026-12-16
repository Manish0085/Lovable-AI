package com.lovable.lovable_ai.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Defines the permissions available for project-level access control.
 *
 * Each permission represents a specific action that a project member
 * is allowed to perform.
 */
@Getter
@RequiredArgsConstructor
public enum ProjectPermission {

    /**
     * Allows viewing project details and resources.
     */
    VIEW("project:view"),

    /**
     * Allows modifying project details and resources.
     */
    EDIT("project:edit"),

    /**
     * Allows deleting a project.
     */
    DELETE("project:delete"),

    /**
     * Allows inviting, updating, and removing project members.
     */
    MANAGE_MEMBERS("project_members:manage"),

    /**
     * Allows viewing project members.
     */
    VIEW_MEMBERS("project_members:view");

    /**
     * String representation of the permission.
     */
    private final String value;
}