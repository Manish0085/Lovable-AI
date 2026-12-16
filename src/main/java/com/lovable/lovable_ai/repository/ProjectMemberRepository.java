package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.constants.ProjectRole;
import com.lovable.lovable_ai.entity.ProjectMember;
import com.lovable.lovable_ai.entity.ProjectMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing project membership and role assignments.
 *
 * Provides queries for retrieving project members, checking member roles,
 * and counting projects owned by a user.
 */
public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, ProjectMemberId> {

    /**
     * Retrieves all members associated with a project.
     *
     * @param projectId project identifier
     * @return list of project members
     */
    List<ProjectMember> findByIdProjectId(UUID projectId);

    /**
     * Retrieves the role assigned to a user within a project.
     *
     * @param projectId project identifier
     * @param userId user identifier
     * @return optional project role
     */
    @Query("""
            SELECT pm.projectRole
            FROM ProjectMember pm
            WHERE pm.id.projectId = :projectId
            AND pm.id.userId = :userId
            """)
    Optional<ProjectRole> findRoleByProjectIdAndUserId(
            @Param("projectId") UUID projectId,
            @Param("userId") UUID userId
    );

    /**
     * Counts the number of projects owned by a specific user.
     *
     * @param userId user identifier
     * @return number of projects owned by the user
     */
    @Query("""
            SELECT COUNT(pm)
            FROM ProjectMember pm
            WHERE pm.id.userId = :userId
            AND pm.projectRole = com.lovable.lovable_ai.constants.ProjectRole.OWNER
            """)
    long countProjectOwnedByUser(@Param("userId") UUID userId);
}