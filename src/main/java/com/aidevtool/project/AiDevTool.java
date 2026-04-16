package com.aidevtool.project;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.ai.core.AIEnhancer;
import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.CoverageResult;
import com.aidevtool.project.model.Language;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.output.adapter.TestOutputAdapter;
import com.aidevtool.project.output.core.DocGenerator;
import com.aidevtool.project.output.core.OutputEngine;
import com.aidevtool.project.parser.ParseResult;
import com.aidevtool.project.parser.ParserEngine;
import com.aidevtool.project.planner.adapter.CoverageAdapter;
import com.aidevtool.project.planner.adapter.TestStrategyAdapter;
import com.aidevtool.project.planner.core.CoverageAnalyzer;
import com.aidevtool.project.planner.core.TestStrategyBuilder;

import org.springframework.stereotype.Component;
import picocli.CommandLine;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

@Component
@CommandLine.Command(name = "aidevtool", mixinStandardHelpOptions = true, version = "1.0", description = "SwagTest AI - Intelligent API Test & Docs Generator")
public class AiDevTool implements Callable<Integer> {

    @CommandLine.Option(names = { "-p", "--path" }, required = true, description = "Path to project root")
    private File projectPath;

    @CommandLine.Option(names = { "-m",
            "--mode" }, description = "Mode: test | coverage | docs | all", defaultValue = "all")
    private String mode;

    @CommandLine.Option(names = {
            "--apply" }, description = "Write generated files into target project", defaultValue = "false")
    private boolean apply;

    // ✅ AI Flags
    @CommandLine.Option(names = "--ai-enhance", description = "Enable AI enhancement of generated tests", defaultValue = "false")
    private boolean aiEnhance;

    @CommandLine.Option(names = "--api-key", description = "API key for AI provider (Groq/OpenAI)")
    private String apiKey;

    @Override
    public Integer call() throws Exception {

        if (!projectPath.exists()) {
            System.err.println("❌ Invalid path: " + projectPath.getAbsolutePath());
            return 1;
        }

        System.out.println("🔍 Running AI Dev Tool...");
        System.out.println("📂 Project: " + projectPath.getAbsolutePath());

        // ----------------------------
        // 1. Parse Endpoints & Detect Language
        // ----------------------------
        ParserEngine parserEngine = new ParserEngine();
        ParseResult parseResult = parserEngine.parse(projectPath);

        List<ClassMetadata> metadata = parseResult.metadataList();
        Language language = parseResult.language();

        // 🌟 Extract the clean endpoints list from the metadata 🌟
        List<ApiEndpoint> endpoints = metadata.stream()
                .flatMap(m -> m.endpoints().stream())
                .toList();

        if (endpoints.isEmpty()) {
            System.out.println("⚠️ No endpoints found.");
            return 0;
        }

        System.out.println("🎯 Found " + endpoints.size() + " endpoints");
        System.out.println("🔤 Detected language: " + language);

        // ----------------------------
        // 2. Resolve Adapters
        // ----------------------------
        TestStrategyAdapter strategyAdapter = AdapterFactory.getStrategyAdapter(language);
        CoverageAdapter coverageAdapter = AdapterFactory.getCoverageAdapter(language);
        TestOutputAdapter testOutputAdapter = AdapterFactory.getTestOutputAdapter(language);

        // ----------------------------
        // 3. Intelligence Engine
        // ----------------------------
        CoverageResult coverage;

        // 1️⃣ RUN COVERAGE FIRST
        if (mode.equalsIgnoreCase("coverage") || mode.equalsIgnoreCase("all") || mode.equalsIgnoreCase("test")) {
            CoverageAnalyzer analyzer = new CoverageAnalyzer();
            // Coverage only needs the clean endpoints!
            coverage = analyzer.analyze(endpoints, coverageAdapter, projectPath);
        } else {
            coverage = new CoverageResult(List.of(), List.of());
        }

        List<TestPlan> plans = List.of();

        // 2️⃣ RUN TEST GENERATOR SECOND
        if (mode.equalsIgnoreCase("test") || mode.equalsIgnoreCase("all")) {
            TestStrategyBuilder builder = new TestStrategyBuilder();

            List<ApiEndpoint> endpointsToTest = endpoints;

            if (mode.equalsIgnoreCase("all")) {
                final List<String> missingLabels = coverage.missing();

                endpointsToTest = endpoints.stream()
                        .filter(ep -> {
                            String label = ep.httpMethod() + " " + ep.routePath();
                            return missingLabels.contains(label);
                        })
                        .toList();

                System.out.println(
                        "💡 Smart Mode: Skipping " + coverage.covered().size() + " endpoints that already have tests.");
                System.out.println("🧪 Generating tests for " + endpointsToTest.size() + " missing endpoints...");
            }

            // Test Planner only needs the clean endpoints!
            plans = builder.build(endpointsToTest, strategyAdapter);
        }

        // ----------------------------
        // 4. AI Setup (Required for Docs & Enhanced Tests)
        // ----------------------------
        AIEnhancer aiEnhancer = new AIEnhancer();
        AIEnhancerAdapter aiAdapter = null;

        boolean wantsDocs = mode.equalsIgnoreCase("docs") || mode.equalsIgnoreCase("all");
        boolean needsAi = aiEnhance || wantsDocs;

        if (needsAi) {
            if (apiKey == null || apiKey.isBlank()) {
                System.err.println(
                        "⚠️ API key (--api-key) is required for AI Docs or AI Enhancement. Skipping AI features.");
            } else {
                aiAdapter = AdapterFactory.getAIEnhancer(language, apiKey);
                if (aiEnhance) {
                    System.out.println("🤖 AI Test Enhancement Enabled");
                }
            }
        }

        // ----------------------------
        // 4.5 API Docs Generation
        // ----------------------------
        if (wantsDocs) {
            if (aiAdapter == null) {
                System.err.println("⚠️ Skipping API Documentation: No AI API Key provided.");
            } else {
                System.out.println("\n📚 Starting API Documentation Phase...");
                DocGenerator docGenerator = new DocGenerator(aiAdapter);

                // Generate the docs in memory
                Map<String, String> documentedCode = docGenerator.generateDocs(metadata, projectPath);

                // If --apply is true, overwrite the original files!
                if (apply && !documentedCode.isEmpty()) {
                    System.out.println("\n💾 Applying OpenAPI annotations to source files...");
                    docGenerator.applyDocs(documentedCode, projectPath);
                } else if (!documentedCode.isEmpty()) {
                    System.out.println("\n👀 Docs generated in memory. Run with --apply to overwrite source files.");
                }
            }
        }

        // ----------------------------
        // 5. Output Engine (Test Generation & Reports)
        // ----------------------------
        // If mode is ONLY "docs", we can skip generating tests/reports
        if (!mode.equalsIgnoreCase("docs")) {
            OutputEngine outputEngine = new OutputEngine(testOutputAdapter);
            String projectName = projectPath.getName();

            // Pass 'metadata' instead of 'endpoints' to OutputEngine
            // This gives the AI the source code and imports it needs to write real tests!
            outputEngine.run(
                    metadata,
                    plans,
                    coverage,
                    projectPath,
                    projectName,
                    apply,
                    aiEnhancer,
                    aiAdapter,
                    aiEnhance);
        }

        System.out.println("\n✅ Execution completed.");
        return 0;
    }
}
