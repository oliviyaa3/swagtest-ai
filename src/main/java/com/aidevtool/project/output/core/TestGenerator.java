package com.aidevtool.project.output.core;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.ai.core.AIEnhancer;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.model.TestType;
import com.aidevtool.project.output.adapter.TestOutputAdapter;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class TestGenerator {

    private final TestOutputAdapter adapter;
    private final AIEnhancer aiEnhancer;
    private final AIEnhancerAdapter aiAdapter;
    private final boolean aiEnabled;

    public TestGenerator(TestOutputAdapter adapter, AIEnhancer aiEnhancer, AIEnhancerAdapter aiAdapter,
            boolean aiEnabled) {
        this.adapter = adapter;
        this.aiEnhancer = aiEnhancer;
        this.aiAdapter = aiAdapter;
        this.aiEnabled = aiEnabled;
    }

    public Map<String, String> preview(List<TestPlan> plans, List<ClassMetadata> metadataList) {
        Map<String, String> previews = new LinkedHashMap<>();

        // Group by Class Name
        Map<String, List<TestPlan>> groupedByClass = plans.stream()
                .collect(Collectors.groupingBy(TestPlan::className));

        for (Map.Entry<String, List<TestPlan>> entry : groupedByClass.entrySet()) {
            String className = entry.getKey();
            List<TestPlan> classPlans = entry.getValue();

            // 🌟 FIX: Find the specific ClassMetadata for this class 🌟
            ClassMetadata classMetadata = metadataList.stream()
                    .filter(m -> m.className().equals(className))
                    .findFirst()
                    .orElse(null);

            if (classMetadata == null)
                continue;

            String packageName = classMetadata.packageName();

            // Process UNIT and INTEGRATION tests separately
            for (TestType type : TestType.values()) {

                List<TestPlan> typePlans = classPlans.stream()
                        .filter(p -> p.testType() == type)
                        .toList();

                if (typePlans.isEmpty())
                    continue;

                // 1. Generate Base Code (Pass classMetadata)
                String baseCode = adapter.renderTestClass(className, packageName, typePlans, classMetadata, type);
                String finalCode = baseCode;

                // 2. AI Enhancement
                if (aiEnabled && aiEnhancer != null && aiAdapter != null) {
                    try {
                        System.out.println("🤖 Enhancing " + type + " test for: " + className);

                        // Merge plans for richer AI context
                        TestPlan mergedPlan = new TestPlan(
                                className,
                                "AllMethods",
                                typePlans.stream().flatMap(p -> p.testCases().stream()).toList(),
                                type);

                        // 🌟 FIX: Pass the single classMetadata to the AI 🌟
                        String enhancedCode = aiEnhancer.enhance(mergedPlan, baseCode, classMetadata, aiAdapter, true);

                        if (enhancedCode != null && !enhancedCode.isBlank() && !enhancedCode.equals(baseCode)) {
                            System.out.println("✅ AI enhancement applied for: " + className + " (" + type + ")");
                            finalCode = enhancedCode;
                        }
                    } catch (Exception e) {
                        System.err.println("❌ AI enhancement failed for " + className + ": " + e.getMessage());
                    }
                }

                // 3. Store Result (adapter determines *Test.java vs *IT.java)
                String relativePath = adapter.testFilePath(className, packageName, type);
                previews.put(relativePath, finalCode);
            }
        }

        return previews;
    }

    public void apply(Map<String, String> testFiles, File projectRoot) throws Exception {
        for (Map.Entry<String, String> entry : testFiles.entrySet()) {
            String relativePath = entry.getKey();
            String testCode = entry.getValue();

            Path filePath = projectRoot.toPath().resolve(relativePath);
            Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, testCode);

            System.out.println("  ✅ Written: " + relativePath);
        }
    }
}
