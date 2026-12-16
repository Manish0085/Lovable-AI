package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing project files.
 *
 * Provides database operations for retrieving, storing,
 * updating, and deleting files associated with projects.
 */
public interface ProjectFileRepository extends JpaRepository<ProjectFile, UUID> {

    /**
     * Retrieves all files belonging to a specific project.
     *
     * @param projectId project identifier
     * @return list of project files
     */
    List<ProjectFile> findByProjectId(UUID projectId);

    /**
     * Retrieves a project file using its project ID and file path.
     *
     * @param projectId project identifier
     * @param path file path within the project
     * @return optional matching project file
     */
    Optional<ProjectFile> findByProjectIdAndPath(UUID projectId, String path);
}