package com.aidevtool.project.output.java;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.TestCase;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.model.TestType;
import com.aidevtool.project.output.adapter.TestOutputAdapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JavaTestOutputAdapter implements TestOutputAdapter {

    @Override
    public String testFileName(String className, TestType type) {
        if (type == TestType.INTEGRATION) {
            if (className.endsWith("Controller")) {
                return className.replace("Controller", "ControllerIT.java");
            }
            return className + "IT.java";
        } else {
            return className + "Test.java";
        }
    }

    @Override
    public String testFilePath(String className, String packageName, TestType type) {
        String basePath = "src/test/java/";
        String packagePath = packageName.replace(".", "/") + "/";
        return basePath + packagePath + testFileName(className, type);
    }

    @Override
    public String renderTestClass(String className, String packageName, List<TestPlan> plans, ClassMetadata metadata,
            TestType type) {

        StringBuilder sb = new StringBuilder();

        if (packageName != null && !packageName.isBlank()) {
            sb.append("package ").append(packageName).append(";\n\n");
        }

        String testClassName = testFileName(className, type).replace(".java", "");
        sb.append("import org.junit.jupiter.api.Test;\n");

        if (type == TestType.UNIT) {
            sb.append("import org.junit.jupiter.api.extension.ExtendWith;\n");
            sb.append("import org.mockito.InjectMocks;\n");
            sb.append("import org.mockito.Mock;\n");
            sb.append("import org.mockito.junit.jupiter.MockitoExtension;\n\n");
            sb.append("@ExtendWith(MockitoExtension.class)\n");
            sb.append("class ").append(testClassName).append(" {\n\n");
            sb.append("    @InjectMocks\n");
            String variableName = className.substring(0, 1).toLowerCase() + className.substring(1);
            sb.append("    private ").append(className).append(" ").append(variableName).append(";\n\n");
        } else {
            sb.append("import org.springframework.beans.factory.annotation.Autowired;\n");
            sb.append("import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;\n");
            sb.append("import org.springframework.boot.test.context.SpringBootTest;\n");
            sb.append("import org.springframework.http.MediaType;\n");
            sb.append("import org.springframework.test.web.servlet.MockMvc;\n");
            sb.append("import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;\n");
            sb.append("import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;\n\n");
            sb.append("@SpringBootTest\n");
            sb.append("@AutoConfigureMockMvc\n");
            sb.append("class ").append(testClassName).append(" {\n\n");
            sb.append("    @Autowired\n");
            sb.append("    private MockMvc mockMvc;\n\n");
        }

        // 🌟 FIX: Extract endpoints from the ClassMetadata object 🌟
        Map<String, ApiEndpoint> endpointMap = new HashMap<>();
        for (ApiEndpoint ep : metadata.endpoints()) {
            endpointMap.put(ep.methodName(), ep);
        }

        for (TestPlan plan : plans) {
            ApiEndpoint endpoint = endpointMap.get(plan.methodName());

            // Safety check in case a plan exists for a method not in metadata
            if (endpoint == null)
                continue;

            for (TestCase testCase : plan.testCases()) {
                sb.append(renderTestMethod(testCase, endpoint, type));
            }
        }

        sb.append("}\n");
        return sb.toString();
    }

    private String renderTestMethod(TestCase testCase, ApiEndpoint endpoint, TestType type) {
        StringBuilder sb = new StringBuilder();
        sb.append("    @Test\n");
        String safeDesc = testCase.description().replaceAll("[^a-zA-Z0-9]", " ").trim().replaceAll(" +", "_");
        // Prevents duplicate names!
        String testName = "test_" + endpoint.methodName() + "_" + safeDesc;
        sb.append("    void ").append(testName).append("() throws Exception {\n");
        sb.append("        // TODO: AI will implement ").append(type).append(" test here\n");
        sb.append("    }\n\n");
        return sb.toString();
    }

    @Override
    public String testFileExtension() {
        return ".java";
    }
}
