package com.aidevtool.project.model;

import java.util.List;
import java.util.Map;

public record ClassMetadata(
        String className,
        String packageName,
        List<String> imports,
        List<String> injectedDependencies,
        Map<String, String> methodSourceCodes, // Maps methodName -> sourceCode
        List<ApiEndpoint> endpoints) {
}
