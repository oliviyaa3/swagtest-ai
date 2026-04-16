package com.aidevtool.project.planner.adapter;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.TestCase;
import java.util.*;

public interface TestStrategyAdapter {

    List<TestCase> buildHappyPath(ApiEndpoint endpoint);

    List<TestCase> buildValidationTests(ApiEndpoint endpoint);

    List<TestCase> buildNegativeTests(ApiEndpoint endpoint);
}