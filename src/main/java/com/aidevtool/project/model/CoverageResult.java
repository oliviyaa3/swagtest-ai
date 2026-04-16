package com.aidevtool.project.model;

import java.util.List;

public record CoverageResult(
        List<String> covered,
        List<String> missing
) {}