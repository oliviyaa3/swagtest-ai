package com.aidevtool.project.planner.java;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.TestCase;
import com.aidevtool.project.planner.adapter.TestStrategyAdapter;
import java.util.List;
import java.util.ArrayList;

public class JavaTestStrategyAdapter implements TestStrategyAdapter {

    @Override
    public List<TestCase> buildHappyPath(ApiEndpoint ep) {
        return List.of(new TestCase(
                "test" + capitalize(ep.methodName()),
                "Happy path",
                ep.httpMethod(),
                ep.routePath(),
                "200"));
    }

    @Override
    public List<TestCase> buildValidationTests(ApiEndpoint ep) {
        if (ep.validations().isEmpty())
            return List.of();

        return List.of(new TestCase(
                "shouldFail_whenInvalidInput_" + ep.methodName(),
                "Validation failure",
                ep.httpMethod(),
                ep.routePath(),
                "400"));
    }

    @Override
    public List<TestCase> buildNegativeTests(ApiEndpoint ep) {
        List<TestCase> list = new ArrayList<>();

        if (ep.params().stream().anyMatch(p -> p.isPathVariable())) {
            list.add(new TestCase(
                    "shouldReturn404_" + ep.methodName(),
                    "Not found case",
                    ep.httpMethod(),
                    ep.routePath(),
                    "404"));
        }

        return list;
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}