package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectFileRepository extends JpaRepository<ProjectFile, UUID> {
    List<ProjectFile> findByProjectId(UUID projectId);

    Optional<ProjectFile> findByIdAndPath(UUID projectId, String filePath);
}
