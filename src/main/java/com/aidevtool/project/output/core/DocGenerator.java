package com.aidevtool.project.output.core;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.model.ClassMetadata;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DocGenerator {

    private final AIEnhancerAdapter aiAdapter;

    public DocGenerator(AIEnhancerAdapter aiAdapter) {
        this.aiAdapter = aiAdapter;
    }

    // 🌟 Notice we now pass in 'File projectRoot' so we can find the files on disk!
    public Map<String, String> generateDocs(List<ClassMetadata> metadataList, File projectRoot) {
        Map<String, String> documentedFiles = new LinkedHashMap<>();

        for (ClassMetadata metadata : metadataList) {
            System.out.println("📝 Generating OpenAPI docs for: " + metadata.className());

            try {
                // 1. Reconstruct the standard Maven/Gradle file path
                // e.g. "src/main/java/com/ecommerce/project/controller/MyController.java"
                String packagePath = metadata.packageName().replace(".", "/");
                String relativePath = "src/main/java/" + packagePath + "/" + metadata.className() + ".java";
                Path fullPath = projectRoot.toPath().resolve(relativePath);

                // 2. Read the FULL original source code directly from the disk
                if (!Files.exists(fullPath)) {
                    System.err.println("  ⚠️ Could not find source file at: " + fullPath);
                    continue;
                }
                String originalSourceCode = Files.readString(fullPath);

                // 3. Create the prompt for the AI
                String systemPrompt = "You are an expert Java developer. " +
                        "Take the following Spring Boot controller and add OpenAPI 3 annotations " +
                        "(@Tag, @Operation, @ApiResponses, @Parameter). " +
                        "Do not change the business logic. Only add imports and annotations. " +
                        "Return ONLY the raw Java code, no markdown formatting.";

                // 4. Call the AI using your JavaAIEnhancer
                String documentedCode = aiAdapter.generateDocs(systemPrompt, originalSourceCode);

                if (documentedCode != null && !documentedCode.isBlank()) {
                    // Store it using the relativePath as the key
                    documentedFiles.put(relativePath, documentedCode);
                    System.out.println("  ✅ Docs generated for " + metadata.className());
                }
            } catch (Exception e) {
                System.err.println("  ❌ Failed to generate docs for " + metadata.className() + ": " + e.getMessage());
            }
        }
        return documentedFiles;
    }

    public void applyDocs(Map<String, String> documentedFiles, File projectRoot) throws Exception {
        for (Map.Entry<String, String> entry : documentedFiles.entrySet()) {
            Path filePath = projectRoot.toPath().resolve(entry.getKey());
            Files.writeString(filePath, entry.getValue());
            System.out.println("  💾 Overwrote file with docs: " + entry.getKey());
        }
    }
}
