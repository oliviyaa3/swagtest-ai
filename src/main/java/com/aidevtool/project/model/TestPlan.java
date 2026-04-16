package com.aidevtool.project.model;

import java.util.List;

public record TestPlan(
                String className,
                String methodName,
                List<TestCase> testCases,
                TestType testType) {
}
