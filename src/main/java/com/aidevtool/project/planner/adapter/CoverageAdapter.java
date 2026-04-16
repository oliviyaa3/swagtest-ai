package com.aidevtool.project.planner.adapter;

import com.aidevtool.project.model.ApiEndpoint;
import java.io.File;
import java.util.Set;

public interface CoverageAdapter {

    Set<String> findTestMethods(File projectRoot) throws Exception;

    boolean matchesTest(ApiEndpoint endpoint, Set<String> testMethods);
}