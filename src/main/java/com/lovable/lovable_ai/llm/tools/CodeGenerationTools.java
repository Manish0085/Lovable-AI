package com.lovable.lovable_ai.llm.tools;


import com.lovable.lovable_ai.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//@Component
@RequiredArgsConstructor
@Slf4j
public class CodeGenerationTools {


    private final ProjectFileService projectFileService;
    private final UUID projectId;

    @Tool(name = "read_files",
    description = "Read the content of file. Only input the names present inside the FILE_TREE. DO NOT input any path which is not present under the FILE_TREE")
    public List<String> readFile(
            @ToolParam(description = "List of related paths (e.g., ['src/App.jsx'])")
            List<String> paths
    ) {
        List<String> result = new ArrayList<>();
        for (String path: paths) {
            String cleanPath = path.startsWith("/")? path.substring(1): path;

            log.info("Reading file: {}", cleanPath);

            String content = projectFileService.getFileContent(projectId, cleanPath).content();
            result.add(String.format(
                    "--- START OF FILE: %s ---\n%s\n--- END OF FILE ---",
                    cleanPath, content
            ));
        }
        return result;
    }
}
