package com.aidevtool.project.parser;

import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.Language;

import java.io.File;
import java.util.List;

public interface CodeParser {

    /**
     * Extract API endpoints from a given source file
     */
    List<ClassMetadata> extractMetadata(File sourceFile) throws Exception;

    /**
     * Whether this parser supports the given file
     */
    boolean supports(File file);

    /**
     * The programming language this parser handles
     */
    Language language();
}