package com.aidevtool.project.ai.core;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.TestPlan;

public class AIEnhancer {
    public String enhance(TestPlan plan, String baseCode, ClassMetadata metadata, AIEnhancerAdapter adapter,
            boolean enabled) {
        if (!enabled || adapter == null)
            return baseCode;

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String attemptLog = attempt > 1 ? " (Attempt " + attempt + ")" : "";
                System.out.println("🤖 Enhancing test using AI for: " + plan.className() + attemptLog);
                return adapter.enhance(plan, baseCode, metadata);
            } catch (Exception e) {
                if (e.getMessage() != null
                        && (e.getMessage().contains("rate_limit") || e.getMessage().contains("429"))) {
                    System.out.println("⏳ Rate limit hit. Pausing for 5 seconds...");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    if (attempt == maxRetries)
                        return baseCode;
                } else {
                    System.err.println("⚠️ AI failed, using base test for: " + plan.className());
                    return baseCode;
                }
            }
        }
        return baseCode;
    }
}
