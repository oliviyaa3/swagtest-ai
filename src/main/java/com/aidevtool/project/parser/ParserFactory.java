package com.aidevtool.project.parser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ParserFactory {

    private static final List<CodeParser> parsers = new ArrayList<>();

    static {
        // Register all parsers here
        parsers.add(new SpringBootParser());
        // parsers.add(new PythonFastAPIParser());
        // Future:
        // parsers.add(new NodeParser());

    }

    /**
     * Returns the appropriate parser for a given file
     */
    public static CodeParser getParser(File file) {

        return parsers.stream()
                .filter(parser -> parser.supports(file))
                .findFirst()
                .orElseThrow(() -> new UnsupportedOperationException("No parser found for file: " + file.getName()));
    }

    /**
     * Check if any parser supports the given file
     */
    public static boolean hasParser(File file) {
        return parsers.stream().anyMatch(parser -> parser.supports(file));
    }

    /**
     * Get all parsers (useful for bulk processing)
     */
    public static List<CodeParser> getAllParsers() {
        return parsers;
    }
}