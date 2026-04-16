package com.aidevtool.project.ai.java;

import com.aidevtool.project.ai.adapter.AIEnhancerAdapter;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.TestType;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class JavaAIEnhancer implements AIEnhancerAdapter {

    private final ChatLanguageModel model;

    public JavaAIEnhancer(String apiKey) {
        this.model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl("https://api.groq.com/openai/v1")
                .modelName("llama-3.3-70b-versatile")
                .temperature(0.2) // Low temperature is perfect for code generation!
                .build();
    }

    @Override
    public String enhance(TestPlan plan, String baseCode, ClassMetadata metadata) {
        String prompt = buildPrompt(plan, baseCode, metadata);
        return sanitize(model.generate(prompt));
    }

    // 🌟 NEW: Implemented generateDocs using your existing LangChain4j model 🌟
    @Override
    public String generateDocs(String systemPrompt, String originalSourceCode) {
        String prompt = systemPrompt + "\n\nHere is the original source code:\n```java\n" + originalSourceCode
                + "\n```";

        try {
            System.out.println("    🤖 Asking Llama-3.3 to generate OpenAPI annotations...");
            String response = model.generate(prompt);
            return sanitize(response);
        } catch (Exception e) {
            System.err.println("    ❌ AI Doc Generation failed: " + e.getMessage());
            return null; // Return null so we don't overwrite the user's file with an error
        }
    }

    private String buildPrompt(TestPlan plan, String baseCode, ClassMetadata metadata) {
        StringBuilder methodsContext = new StringBuilder();
        for (ApiEndpoint ep : metadata.endpoints()) {
            methodsContext.append("Method: ").append(ep.methodName()).append("\n");
            methodsContext.append("Source Code:\n").append(metadata.methodSourceCodes().get(ep.methodName()))
                    .append("\n\n");
        }

        String originalImports = String.join(", ", metadata.imports());
        String dependencies = String.join(", ", metadata.injectedDependencies());

        String typeInstructions = plan.testType() == TestType.UNIT
                ? "- This is a UNIT TEST.\n- Use Mockito (@Mock, @InjectMocks).\n- You MUST mock these specific dependencies: "
                        + dependencies
                        + "\n- Use `when(...).thenReturn(...)` based on the method logic.\n- DO NOT use @SpringBootTest or MockMvc."
                : "- This is an INTEGRATION TEST.\n- Use MockMvc to perform requests.\n- DO NOT mock the primary services; test the full slice.\n- Expect database or service interactions to happen naturally.";

        return """
                You are an expert Spring Boot test engineer. Improve this test class based on the implementation logic.

                STRICT RULES:
                %s
                - Write meaningful assertions based on the source code.
                - Generate realistic test data.
                - USE THESE EXACT IMPORTS to prevent compilation errors: %s
                - ALWAYS import `org.springframework.http.HttpStatus` and `org.springframework.http.ResponseEntity` if used.
                - Return ONLY valid Java code. Do not include markdown formatting.

                Context for Class: %s

                %s

                Base Code to Enhance:
                %s
                """
                .formatted(typeInstructions, originalImports, plan.className(), methodsContext.toString(), baseCode);
    }

    private String sanitize(String response) {
        return response.replace("```java", "").replace("```", "").trim();
    }
}
