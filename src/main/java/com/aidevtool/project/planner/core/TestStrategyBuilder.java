package com.aidevtool.project.planner.core;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.TestCase;
import com.aidevtool.project.model.TestPlan;
import com.aidevtool.project.model.TestType;
import com.aidevtool.project.planner.adapter.TestStrategyAdapter;
import java.util.List;
import java.util.ArrayList;

public class TestStrategyBuilder {

    public List<TestPlan> build(List<ApiEndpoint> endpoints, TestStrategyAdapter adapter) {
        List<TestPlan> plans = new ArrayList<>();

        for (ApiEndpoint endpoint : endpoints) {
            List<TestCase> cases = new ArrayList<>();
            cases.addAll(adapter.buildHappyPath(endpoint));
            cases.addAll(adapter.buildValidationTests(endpoint));
            cases.addAll(adapter.buildNegativeTests(endpoint));

            // Generate BOTH Unit and Integration plans
            plans.add(new TestPlan(endpoint.className(), endpoint.methodName(), cases, TestType.UNIT));
            plans.add(new TestPlan(endpoint.className(), endpoint.methodName(), cases, TestType.INTEGRATION));
        }

        return plans;
    }
}
