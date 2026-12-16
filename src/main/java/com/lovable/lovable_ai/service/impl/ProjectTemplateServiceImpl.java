
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.entity.Project;
import com.lovable.lovable_ai.entity.ProjectFile;
import com.lovable.lovable_ai.exception.ResourceNotFoundException;
import com.lovable.lovable_ai.repository.ProjectFileRepository;
import com.lovable.lovable_ai.repository.ProjectRepository;
import com.lovable.lovable_ai.service.ProjectTemplateService;
import io.minio.CopyObjectArgs;
import io.minio.CopySource;
import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.messages.Item;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Initializes new projects using files from a predefined MinIO template.
 *
 * Copies template objects into the project's storage prefix and
 * persists corresponding project file metadata.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjectTemplateServiceImpl implements ProjectTemplateService {

    MinioClient minioClient;
    ProjectFileRepository projectFileRepository;
    ProjectRepository projectRepository;

    @Value("${minio.template-bucket:starter-projects}")
    String templateBucket;

    @Value("${minio.project-bucket}")
    String projectBucket;

    @Value("${minio.template-name:starter-project-template}")
    String templateName;

    /**
     * Initializes a project by copying all files from the configured
     * starter template into the project's MinIO storage prefix.
     *
     * @param projectId project identifier
     */
    @Override
    @Transactional
    public void initializeProjectFromTemplate(UUID projectId) {

        log.info(
                "Starting template initialization for project: {}",
                projectId
        );

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project",
                        projectId.toString()
                ));

        String sourcePrefix = templateName + "/";
        String destinationPrefix = projectId + "/";

        List<ProjectFile> filesToSave = new ArrayList<>();
        List<String> copiedObjectKeys = new ArrayList<>();

        try {

            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(templateBucket)
                            .prefix(sourcePrefix)
                            .recursive(true)
                            .build()
            );

            Instant now = Instant.now();

            for (Result<Item> result : results) {

                Item item = result.get();

                // Ignore directory marker objects.
                if (item.isDir()) {
                    continue;
                }

                String sourceKey = item.objectName();

                // Extract the project-relative file path.
                String cleanPath = sourceKey.substring(
                        sourcePrefix.length()
                );

                validateTemplatePath(cleanPath);

                String destinationKey =
                        destinationPrefix + cleanPath;

                // Copy the actual object from the template bucket.
                minioClient.copyObject(
                        CopyObjectArgs.builder()
                                .bucket(projectBucket)
                                .object(destinationKey)
                                .source(
                                        CopySource.builder()
                                                .bucket(templateBucket)
                                                .object(sourceKey)
                                                .build()
                                )
                                .build()
                );

                copiedObjectKeys.add(destinationKey);

                // Create the corresponding database metadata.
                ProjectFile projectFile = ProjectFile.builder()
                        .project(project)
                        .path(cleanPath)
                        .storageKey(destinationKey)
                        .createdAt(now)
                        .updatedAt(now)
                        .build();

                filesToSave.add(projectFile);
            }

            if (filesToSave.isEmpty()) {

                log.warn(
                        "No template files found. Template: {}, Project: {}",
                        templateName,
                        projectId
                );

                return;
            }

            // Persist all project file metadata.
            projectFileRepository.saveAll(filesToSave);

            log.info(
                    "Template initialization completed. Project: {}, Files copied: {}",
                    projectId,
                    filesToSave.size()
            );

        } catch (Exception ex) {

            log.error(
                    "Template initialization failed for project: {}",
                    projectId,
                    ex
            );

            // Compensate for successfully copied objects.
            cleanupCopiedObjects(copiedObjectKeys);

            throw new IllegalStateException(
                    "Failed to initialize project from template",
                    ex
            );
        }
    }

    /**
     * Validates paths obtained from the trusted template bucket.
     */
    private void validateTemplatePath(String path) {

        if (path == null || path.isBlank()
                || path.startsWith("/")
                || path.indexOf('\\') >= 0
                || path.indexOf('\0') >= 0) {

            throw new IllegalArgumentException(
                    "Invalid template file path"
            );
        }

        String[] segments = path.split("/", -1);

        for (String segment : segments) {

            if (segment.isBlank()
                    || ".".equals(segment)
                    || "..".equals(segment)) {

                throw new IllegalArgumentException(
                        "Invalid template file path"
                );
            }
        }
    }

    /**
     * Removes objects copied before a template initialization failure.
     */
    private void cleanupCopiedObjects(List<String> objectKeys) {

        for (String objectKey : objectKeys) {

            try {

                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(projectBucket)
                                .object(objectKey)
                                .build()
                );

                log.debug(
                        "Removed partially copied template object: {}",
                        objectKey
                );

            } catch (Exception cleanupException) {

                log.error(
                        "Failed to remove partially copied template object: {}",
                        objectKey,
                        cleanupException
                );
            }
        }
    }
}
