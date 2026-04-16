package com.aidevtool.project.output.core;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.TestCase;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.output.model.AnalysisReport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportGenerator {

    private final ObjectMapper mapper;

    public ReportGenerator() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void generate(AnalysisReport report, File outputDir) throws Exception {

        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        ObjectNode root = mapper.createObjectNode();

        root.put("projectName", report.projectName());
        root.put("timestamp", report.timestamp());

        // Summary
        int totalEndpoints = report.endpoints().size();
        int totalTestCases = report.testPlans().stream()
                .mapToInt(p -> p.testCases().size())
                .sum();
        int coveredEndpoints = report.coverage().covered().size();
        int missingEndpoints = report.coverage().missing().size();

        ObjectNode summary = root.putObject("summary");
        summary.put("totalEndpoints", totalEndpoints);
        summary.put("totalTestCases", totalTestCases);
        summary.put("coveredEndpoints", coveredEndpoints);
        summary.put("missingEndpoints", missingEndpoints);

        // Endpoints
        ArrayNode endpointsArray = root.putArray("endpoints");
        for (ApiEndpoint ep : report.endpoints()) {
            ObjectNode node = endpointsArray.addObject();
            node.put("className", ep.className());
            node.put("methodName", ep.methodName());
            node.put("httpMethod", ep.httpMethod());
            node.put("routePath", ep.routePath());
            node.put("returnType", ep.returnType());

            ArrayNode paramsArray = node.putArray("params");
            ep.params().forEach(p -> {
                ObjectNode pNode = paramsArray.addObject();
                pNode.put("name", p.name());
                pNode.put("type", p.type());
                pNode.put("isPathVariable", p.isPathVariable());
                pNode.put("isRequestBody", p.isRequestBody());
                pNode.put("isRequestParam", p.isRequestParam());
            });

            ArrayNode validationsArray = node.putArray("validations");
            ep.validations().forEach(validationsArray::add);

            ArrayNode securityArray = node.putArray("securityAnnotations");
            ep.securityAnnotations().forEach(securityArray::add);
        }

        // Test Plans
        ArrayNode plansArray = root.putArray("testPlans");
        for (TestPlan plan : report.testPlans()) {
            ObjectNode planNode = plansArray.addObject();
            planNode.put("className", plan.className());
            planNode.put("methodName", plan.methodName());

            ArrayNode casesArray = planNode.putArray("testCases");
            for (TestCase tc : plan.testCases()) {
                ObjectNode tcNode = casesArray.addObject();
                tcNode.put("testName", tc.testName());
                tcNode.put("description", tc.description());
                tcNode.put("httpMethod", tc.httpMethod());
                tcNode.put("path", tc.path());
                tcNode.put("expectedStatus", tc.expectedStatus());
            }
        }

        // Coverage
        ObjectNode coverageNode = root.putObject("coverage");
        ArrayNode coveredArray = coverageNode.putArray("covered");
        report.coverage().covered().forEach(coveredArray::add);
        ArrayNode missingArray = coverageNode.putArray("missing");
        report.coverage().missing().forEach(missingArray::add);

        // Write file
        String json = mapper.writeValueAsString(root);
        Path filePath = Path.of(outputDir.getAbsolutePath(), "report.json");
        Files.writeString(filePath, json);

        System.out.println("  ✅ Generated: report.json");
    }
}
