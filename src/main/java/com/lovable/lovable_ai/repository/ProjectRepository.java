package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.constants.ProjectRole;
import com.lovable.lovable_ai.entity.Project;
import com.lovable.lovable_ai.entity.ProjectFile;
import com.lovable.lovable_ai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID>
{

    @Query("""
            SELECT p as Project, pm.projectRole as role
            FROM Project p
            JOIN ProjectMember pm ON pm.project.id = p.id
            WHERE pm.user.id = :userId
                 AND p.deletedAt IS NULL
            ORDER BY p.updatedAt DESC
            """)
    List<ProjectWithRole> findAllAccessibleByUser(@Param("userId") UUID userId);

    @Query("""
            SELECT p FROM Project p
            WHERE p.id = :projectId
                AND p.deletedAt IS NULL
                AND EXISTS (
                    SELECT 1 FROM ProjectMember pm
                    WHERE pm.id.userId = :userId
                    AND pm.id.projectId = :projectId
                )
            """)
    Optional<Project> findAccessibleProjectById(@Param("projectId") UUID projectId,
                                                @Param("userId") UUID uuid);

    Optional<ProjectFile> findByProjectIdAndPath(UUID projectId, String filePath);



    @Query("""
            SELECT p as project, pm.projectRole as role
            FROM Project p
            JOIN ProjectMember pm ON pm.project.id = p.id
            WHERE p.id = :projectId
                AND pm.userId = :userId
                AND p.deletedAt IS NULL        
                
            """)
    Optional<ProjectWithRole> findAccessibleProjectByIdWithRole(@Param("projectId") UUID projectId,
                                                @Param("userId") UUID uuid);


    interface ProjectWithRole {
        Project getProject();
        ProjectRole getRole();
    }
}
