package com.aidevtool.project.planner.core;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.planner.adapter.CoverageAdapter;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import com.aidevtool.project.model.CoverageResult;

public class CoverageAnalyzer {

    public CoverageResult analyze(List<ApiEndpoint> endpoints,
            CoverageAdapter adapter,
            File projectRoot) throws Exception {

        Set<String> testMethods = adapter.findTestMethods(projectRoot);

        List<String> covered = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (ApiEndpoint ep : endpoints) {

            boolean exists = adapter.matchesTest(ep, testMethods);

            String label = ep.httpMethod() + " " + ep.routePath();

            if (exists)
                covered.add(label);
            else
                missing.add(label);
        }

        return new CoverageResult(covered, missing);
    }
}