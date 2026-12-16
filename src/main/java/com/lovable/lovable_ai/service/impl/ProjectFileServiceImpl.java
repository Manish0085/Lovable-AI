
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.project.file.FileContentResponse;
import com.lovable.lovable_ai.dto.project.file.FileNode;
import com.lovable.lovable_ai.entity.Project;
import com.lovable.lovable_ai.entity.ProjectFile;
import com.lovable.lovable_ai.exception.ResourceNotFoundException;
import com.lovable.lovable_ai.mapper.ProjectFileMapper;
import com.lovable.lovable_ai.repository.ProjectFileRepository;
import com.lovable.lovable_ai.repository.ProjectRepository;
import com.lovable.lovable_ai.service.ProjectFileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectFileServiceImpl implements ProjectFileService {

    private final ProjectRepository projectRepository;
    private final ProjectFileRepository projectFileRepository;
    private final MinioClient minioClient;
    private final ProjectFileMapper projectFileMapper;

    @Value("${minio.project-bucket}")
    private String projectBucket;

    /**
     * Retrieves the file tree for a project.
     *
     * @param projectId project identifier
     * @return list of project file nodes
     */
    @Override
    @Transactional(readOnly = true)
    public List<FileNode> getFileTree(UUID projectId) {

        log.debug("Fetching file tree for project: {}", projectId);

        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException(
                    "Project",
                    projectId.toString()
            );
        }

        List<ProjectFile> projectFiles =
                projectFileRepository.findByProjectId(projectId);

        List<FileNode> fileTree =
                projectFileMapper.toListOfFileNode(projectFiles);

        log.debug(
                "File tree retrieved for project {}. File count: {}",
                projectId,
                projectFiles.size()
        );

        return fileTree;
    }

    /**
     * Retrieves the content of a project file from MinIO.
     *
     * @param projectId project identifier
     * @param path file path within the project
     * @return file content response
     */
    @Override
    public FileContentResponse getFileContent(UUID projectId, String path) {

        String cleanPath = normalizePath(path);

        log.debug(
                "Reading project file. Project: {}, Path: {}",
                projectId,
                cleanPath
        );

        ProjectFile projectFile = projectFileRepository
                .findByProjectIdAndPath(projectId, cleanPath)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project file",
                        cleanPath
                ));

        try (InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(projectBucket)
                        .object(projectFile.getStorageKey())
                        .build()
        )) {

            String content = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            log.debug(
                    "Project file retrieved successfully. Project: {}, Path: {}",
                    projectId,
                    cleanPath
            );

            return new FileContentResponse(cleanPath, content);

        } catch (Exception ex) {

            log.error(
                    "Failed to retrieve project file. Project: {}, Path: {}",
                    projectId,
                    cleanPath,
                    ex
            );

            throw new IllegalStateException(
                    "Failed to retrieve project file content",
                    ex
            );
        }
    }

    /**
     * Saves project file content to MinIO and persists its metadata.
     *
     * @param projectId project identifier
     * @param filePath project-relative file path
     * @param fileContent file content
     */
    @Override
    @Transactional
    public void saveFile(
            UUID projectId,
            String filePath,
            String fileContent
    ) {

        String cleanPath = normalizePath(filePath);

        log.info(
                "Saving project file. Project: {}, Path: {}",
                projectId,
                cleanPath
        );

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project",
                        projectId.toString()
                ));

        String objectKey = projectId + "/" + cleanPath;

        byte[] contentBytes = fileContent.getBytes(StandardCharsets.UTF_8);

        boolean uploadedToStorage = false;

        try {

            // Upload the actual file content to MinIO.
            try (ByteArrayInputStream inputStream =
                         new ByteArrayInputStream(contentBytes)) {

                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(projectBucket)
                                .object(objectKey)
                                .stream(inputStream, contentBytes.length, -1)
                                .contentType(determineContentType(cleanPath))
                                .build()
                );
            }

            uploadedToStorage = true;

            // Retrieve existing metadata or create a new record.
            Instant now = Instant.now();

            ProjectFile file = projectFileRepository
                    .findByProjectIdAndPath(projectId, cleanPath)
                    .orElseGet(() -> ProjectFile.builder()
                            .project(project)
                            .path(cleanPath)
                            .storageKey(objectKey)
                            .createdAt(now)
                            .build()
                    );

            file.setStorageKey(objectKey);
            file.setUpdatedAt(now);

            projectFileRepository.save(file);

            log.info(
                    "Project file saved successfully. Project: {}, Path: {}, Size: {} bytes",
                    projectId,
                    cleanPath,
                    contentBytes.length
            );

        } catch (Exception ex) {

            log.error(
                    "Failed to save project file. Project: {}, Path: {}",
                    projectId,
                    cleanPath,
                    ex
            );

            // MinIO operations are not part of the database transaction.
            // Compensate if the upload succeeded but metadata persistence failed.
            if (uploadedToStorage) {
                removeUploadedObject(objectKey);
            }

            throw new IllegalStateException(
                    "Failed to save project file",
                    ex
            );
        }
    }

    /**
     * Removes an uploaded object when metadata persistence fails.
     */
    private void removeUploadedObject(String objectKey) {

        try {

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectKey)
                            .build()
            );

            log.info(
                    "Removed orphaned MinIO object: {}",
                    objectKey
            );

        } catch (Exception ex) {

            log.error(
                    "Failed to clean up MinIO object: {}",
                    objectKey,
                    ex
            );
        }
    }

    /**
     * Normalizes and validates a project-relative file path.
     *
     * Prevents path traversal and invalid object keys.
     */
    private String normalizePath(String path) {

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException(
                    "File path cannot be empty"
            );
        }

        if (path.indexOf('\\') >= 0 || path.indexOf('\0') >= 0) {
            throw new IllegalArgumentException(
                    "Invalid file path"
            );
        }

        String cleanPath = path.replaceFirst("^/+", "");

        if (cleanPath.isBlank() || cleanPath.endsWith("/")) {
            throw new IllegalArgumentException(
                    "Invalid file path"
            );
        }

        String[] segments = cleanPath.split("/", -1);

        for (String segment : segments) {

            if (segment.isBlank()
                    || ".".equals(segment)
                    || "..".equals(segment)) {

                throw new IllegalArgumentException(
                        "Invalid file path"
                );
            }
        }

        return cleanPath;
    }

    /**
     * Determines the MIME type based on the file extension.
     */
    private String determineContentType(String path) {

        String contentType =
                URLConnection.guessContentTypeFromName(path);

        if (contentType != null) {
            return contentType;
        }

        String lowerCasePath = path.toLowerCase(Locale.ROOT);

        if (lowerCasePath.endsWith(".js")
                || lowerCasePath.endsWith(".jsx")
                || lowerCasePath.endsWith(".ts")
                || lowerCasePath.endsWith(".tsx")) {
            return "text/javascript";
        }

        if (lowerCasePath.endsWith(".json")) {
            return "application/json";
        }

        if (lowerCasePath.endsWith(".css")) {
            return "text/css";
        }

        if (lowerCasePath.endsWith(".html")) {
            return "text/html";
        }

        if (lowerCasePath.endsWith(".svg")) {
            return "image/svg+xml";
        }

        if (lowerCasePath.endsWith(".xml")) {
            return "application/xml";
        }

        if (lowerCasePath.endsWith(".md")) {
            return "text/markdown";
        }

        return "text/plain";
    }
}
