package com.aidevtool.project.model;

public record TestCase(
        String testName,
        String description,
        String httpMethod,
        String path,
        String expectedStatus
) {}