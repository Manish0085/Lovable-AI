package com.lovable.lovable_ai.mapper;

import com.lovable.lovable_ai.dto.project.file.FileNode;
import com.lovable.lovable_ai.entity.ProjectFile;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectFileMapper
{
    List<FileNode> toListOfFileNode(List<ProjectFile> projectFileList);
}
