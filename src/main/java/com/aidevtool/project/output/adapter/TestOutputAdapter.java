package com.aidevtool.project.output.adapter;

import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.model.TestType;
import java.util.List;

public interface TestOutputAdapter {
    String renderTestClass(String className, String packageName, List<TestPlan> plans, ClassMetadata metadata,
            TestType type);

    String testFileName(String className, TestType type);

    String testFileExtension();

    String testFilePath(String className, String packageName, TestType type);
}
