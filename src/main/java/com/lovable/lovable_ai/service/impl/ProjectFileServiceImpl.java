package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.project.file.FileContentResponse;
import com.lovable.lovable_ai.dto.project.file.FileNode;
import com.lovable.lovable_ai.service.ProjectFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ProjectFileServiceImpl implements ProjectFileService {
    @Override
    public List<FileNode> getFileTree(UUID projectId, UUID userID) {
        return null;
    }

    @Override
    public FileContentResponse getFileContent(UUID projectId, String path, UUID userId) {
        return null;
    }

    @Override
    public void saveFile(UUID projectId, String filePath, String fileContent) {
        log.info("Saving file: {}", filePath);
        // save the file metadata in the postgres
        // but also save the actual file content in the storage system e.g: S3 or MINIO
    }
}
