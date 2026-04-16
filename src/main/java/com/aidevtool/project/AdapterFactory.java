package com.aidevtool.project;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.ai.java.JavaAIEnhancer;
import com.aidevtool.project.model.Language;
import com.aidevtool.project.output.adapter.TestOutputAdapter;
import com.aidevtool.project.output.java.JavaTestOutputAdapter;
import com.aidevtool.project.planner.adapter.CoverageAdapter;
import com.aidevtool.project.planner.adapter.TestStrategyAdapter;
import com.aidevtool.project.planner.java.JavaCoverageAdapter;
import com.aidevtool.project.planner.java.JavaTestStrategyAdapter;

public class AdapterFactory {

    public static TestStrategyAdapter getStrategyAdapter(Language language) {
        return switch (language) {
            case JAVA -> new JavaTestStrategyAdapter();
            // case PYTHON -> new PythonTestStrategyAdapter();
            // case NODEJS -> new NodeTestStrategyAdapter();
            default -> throw new UnsupportedOperationException(
                    "No test strategy adapter for language: " + language);
        };
    }

    public static CoverageAdapter getCoverageAdapter(Language language) {
        return switch (language) {
            case JAVA -> new JavaCoverageAdapter();
            // case PYTHON -> new PythonCoverageAdapter();
            // case NODEJS -> new NodeCoverageAdapter();
            default -> throw new UnsupportedOperationException(
                    "No coverage adapter for language: " + language);
        };
    }

    public static TestOutputAdapter getTestOutputAdapter(Language language) {
        return switch (language) {
            case JAVA -> new JavaTestOutputAdapter();
            // case PYTHON -> new PythonTestOutputAdapter();
            // case NODEJS -> new NodeTestOutputAdapter();
            default -> throw new UnsupportedOperationException(
                    "No test output adapter for language: " + language);
        };
    }

    public static AIEnhancerAdapter getAIEnhancer(Language language, String apiKey) {
        return switch (language) {
            case JAVA -> new JavaAIEnhancer(apiKey);
            default -> null; // safe fallback
        };
    }
}
