package com.aidevtool.project.model;

import java.util.List;

public record ApiEndpoint(
                String className,
                String methodName,
                String httpMethod,
                String routePath,
                List<Param> params,
                String returnType,
                List<String> validations,
                List<String> securityAnnotations,
                String packageName) {
}
