package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.constants.ProjectRole;
import com.lovable.lovable_ai.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing Project entities.
 *
 * Provides database operations for retrieving projects,
 * checking project accessibility, and fetching project roles
 * assigned to authenticated users.
 */
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    /**
     * Retrieves all non-deleted projects accessible to a user,
     * along with the user's role in each project.
     *
     * @param userId authenticated user identifier
     * @return accessible projects with their assigned roles
     */
    @Query("""
            SELECT p AS project, pm.projectRole AS role
            FROM Project p
            JOIN ProjectMember pm ON pm.id.projectId = p.id
            WHERE pm.id.userId = :userId
              AND p.deletedAt IS NULL
            ORDER BY p.updatedAt DESC
            """)
    List<ProjectWithRole> findAllAccessibleByUser(
            @Param("userId") UUID userId
    );

    /**
     * Retrieves a project if it exists, is not deleted,
     * and the specified user is a member of that project.
     *
     * @param projectId project identifier
     * @param userId user identifier
     * @return accessible project, if found
     */
    @Query("""
            SELECT p
            FROM Project p
            WHERE p.id = :projectId
              AND p.deletedAt IS NULL
              AND EXISTS (
                  SELECT 1
                  FROM ProjectMember pm
                  WHERE pm.id.userId = :userId
                    AND pm.id.projectId = :projectId
              )
            """)
    Optional<Project> findAccessibleProjectById(
            @Param("projectId") UUID projectId,
            @Param("userId") UUID userId
    );

    /**
     * Retrieves an accessible project together with
     * the authenticated user's assigned project role.
     *
     * @param projectId project identifier
     * @param userId user identifier
     * @return project and associated role, if accessible
     */
    @Query("""
            SELECT p AS project, pm.projectRole AS role
            FROM Project p
            JOIN ProjectMember pm ON pm.id.projectId = p.id
            WHERE p.id = :projectId
              AND pm.id.userId = :userId
              AND p.deletedAt IS NULL
            """)
    Optional<ProjectWithRole> findAccessibleProjectByIdWithRole(
            @Param("projectId") UUID projectId,
            @Param("userId") UUID userId
    );

    /**
     * Projection representing a project and the user's role.
     */
    interface ProjectWithRole {

        Project getProject();

        ProjectRole getRole();
    }
}