package com.aidevtool.project.model;

public record Param(
        String name,
        String type,
        boolean isPathVariable,
        boolean isRequestBody,
        boolean isRequestParam,
        boolean isRequired
) {}