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
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectFileServiceImpl implements ProjectFileService {

    private final ProjectRepository projectRepository;
    private final ProjectFileRepository projectFileRepository;
    private MinioClient minioClient;
    private ProjectFileMapper projectFileMapper;


    @Value("${minio.project-bucket}")
    private String projectBucket;

    @Override
    public List<FileNode> getFileTree(UUID projectId) {

        List<ProjectFile> projectFiles = projectFileRepository.findByProjectId(projectId);

        return projectFileMapper.toListOfFileNode(projectFiles);
    }

    @Override
    public FileContentResponse getFileContent(UUID projectId, String path) {
        String objectName = projectId + "/" + path;

        try (
            InputStream is = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectName)
                            .build()))
        {
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return new FileContentResponse(path, content);

        } catch (Exception e) {
                log.error("Failed to read file: {}/{}", projectId, path, e);
                throw new RuntimeException("Failed to read file content", e);
        }
    }

    @Override
    public void saveFile(UUID projectId, String filePath, String fileContent) {
        log.info("Saving file: {}", filePath);
        // save the file metadata in the postgre
        // but also save the actual file content in the storage system e.g: S3 or MINIO

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("PROJECT_NOT_FOUND", "Project not found with id: " + projectId));

        String cleanPath = filePath.startsWith("/")? filePath.substring(1): filePath;
        String objectKey = projectId + "/" + cleanPath;

        try {
            byte[] contentBytes = fileContent.getBytes(StandardCharsets.UTF_8);
            InputStream inputStream = new ByteArrayInputStream(contentBytes);

            // Saving the file in storage
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectKey)
                            .stream(inputStream, contentBytes.length , -1)
                            .contentType(determineContentType(filePath))
                            .build());

            // Saving the metadata
            ProjectFile file = projectFileRepository.findByIdAndPath(projectId, filePath)
                    .orElseGet(() -> ProjectFile.builder()
                            .project(project)
                            .path(cleanPath)
                            .storageKey(objectKey)
                            .createdAt(Instant.now())
                            .build()
                    );
            file.setUpdatedAt(Instant.now());
            projectFileRepository.save(file);

            log.info("Saved file: {}", objectKey);
        } catch (Exception e) {
            log.error("Failed to save file {}/{}", projectId, cleanPath, e);
            throw new RuntimeException("File save failed", e);
        }

    }

    private String determineContentType(String path) {
        String type = URLConnection.guessContentTypeFromName(path);
        if (type != null) return type;

        if (path.endsWith(".js") || path.endsWith(".ts") || path.endsWith(".tsx")) return "text/javascript";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".css")) return "text/css";

        return "text/plain";
    }
}
