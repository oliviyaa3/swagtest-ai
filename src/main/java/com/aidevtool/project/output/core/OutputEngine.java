package com.aidevtool.project.output.core;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.ai.core.AIEnhancer;
import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.CoverageResult;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.output.adapter.TestOutputAdapter;
import com.aidevtool.project.output.model.AnalysisReport;

import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class OutputEngine {

    private final TestOutputAdapter adapter;

    public OutputEngine(TestOutputAdapter adapter) {
        this.adapter = adapter;
    }

    // 🌟 FIX: Accept List<ClassMetadata> instead of List<ApiEndpoint> 🌟
    public void run(
            List<ClassMetadata> metadataList,
            List<TestPlan> plans,
            CoverageResult coverage,
            File projectPath,
            String projectName,
            boolean apply,
            AIEnhancer aiEnhancer,
            AIEnhancerAdapter aiAdapter,
            boolean aiEnhance) throws Exception {

        System.out.println("\n📊 Generating reports...");

        // Extract clean endpoints for the JSON and Markdown reports
        List<ApiEndpoint> endpoints = metadataList.stream()
                .flatMap(m -> m.endpoints().stream())
                .toList();

        // 1. Generate Reports (JSON & Markdown use ApiEndpoint)
        AnalysisReport report = new AnalysisReport(
                projectName,
                Instant.now().toString(),
                endpoints,
                plans,
                coverage);

        File outputDir = new File(projectPath, ".aidevtool");

        ReportGenerator reportGenerator = new ReportGenerator();
        reportGenerator.generate(report, outputDir);

        PRCommentFormatter prFormatter = new PRCommentFormatter();
        String markdown = prFormatter.format(report);
        prFormatter.writeToFile(markdown, outputDir);

        System.out.println("\n⚙️ Generating test code...");

        // 2. Generate Test Files (TestGenerator uses ClassMetadata!)
        TestGenerator testGenerator = new TestGenerator(adapter, aiEnhancer, aiAdapter, aiEnhance);

        // 🌟 FIX: Pass metadataList to the TestGenerator 🌟
        Map<String, String> testFiles = testGenerator.preview(plans, metadataList);

        // 3. Apply to project if requested
        if (apply && !testFiles.isEmpty()) {
            System.out.println("\n💾 Applying generated tests to project...");
            testGenerator.apply(testFiles, projectPath);
        } else if (!testFiles.isEmpty()) {
            System.out.println("\n👀 Preview only. Run with --apply to write files.");
        }
    }
}
