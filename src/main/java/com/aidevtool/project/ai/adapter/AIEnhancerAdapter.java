package com.aidevtool.project.ai.adapter;

import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.TestPlan;

/**
 * AIEnhancerAdapter defines a contract for enhancing generated test code
 * using AI models (LLMs).
 *
 * This interface is language-agnostic and allows different implementations
 * for Java, Python, Node.js, etc.
 */
public interface AIEnhancerAdapter {

    /**
     * Enhances the base deterministic test code using AI.
     *
     * @param plan     TestPlan containing metadata and test cases
     * @param baseCode Deterministically generated test code
     * @return Enhanced test code (or baseCode fallback if unchanged)
     */
    String enhance(TestPlan plan, String baseCode, ClassMetadata metadata);

    String generateDocs(String systemPrompt, String originalSourceCode);
}