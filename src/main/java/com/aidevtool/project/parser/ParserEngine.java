package com.aidevtool.project.parser;

import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.Language;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ParserEngine {

    public ParseResult parse(File root) throws Exception {

        // CHANGED: Use ClassMetadata instead of ApiEndpoint
        List<ClassMetadata> metadataList = new ArrayList<>();
        Language detectedLanguage = null;

        List<File> sourceFiles = findSourceFiles(root);

        for (File file : sourceFiles) {
            try {
                CodeParser parser = ParserFactory.getParser(file);

                if (detectedLanguage == null) {
                    detectedLanguage = parser.language();
                }

                metadataList.addAll(parser.extractMetadata(file));

            } catch (UnsupportedOperationException ignored) {
                // skip unsupported files
            } catch (Exception e) {
                System.err.println("⚠️ Error parsing " + file.getName() + ": " + e.getMessage());
            }
        }

        if (detectedLanguage == null) {
            detectedLanguage = Language.JAVA; // fallback
        }

        // CHANGED: Pass metadataList to the result
        return new ParseResult(detectedLanguage, metadataList);
    }

    private List<File> findSourceFiles(File path) throws Exception {
        List<File> files = new ArrayList<>();

        if (path.isFile()) {
            files.add(path);
            return files;
        }

        // Collect all source files that any registered parser supports
        try (Stream<java.nio.file.Path> paths = Files.walk(path.toPath())) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> ParserFactory.hasParser(p.toFile()))
                    .forEach(p -> files.add(p.toFile()));
        }

        return files;
    }
}
