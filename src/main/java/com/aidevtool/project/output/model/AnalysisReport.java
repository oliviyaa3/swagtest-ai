package com.aidevtool.project.output.model;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.CoverageResult;
import com.aidevtool.project.model.TestPlan;

import java.util.List;

public record AnalysisReport(
                String projectName,
                String timestamp,
                List<ApiEndpoint> endpoints,
                List<TestPlan> testPlans,
                CoverageResult coverage) {
}
