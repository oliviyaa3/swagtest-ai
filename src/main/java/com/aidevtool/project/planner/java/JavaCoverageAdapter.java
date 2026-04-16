package com.aidevtool.project.planner.java;

import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.io.File;
import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.planner.adapter.CoverageAdapter;

public class JavaCoverageAdapter implements CoverageAdapter {

    @Override
    public Set<String> findTestMethods(File root) throws Exception {

        Set<String> methods = new HashSet<>();

        File testDir = new File(root, "src/test/java");

        if (!testDir.exists())
            return methods;

        Files.walk(testDir.toPath())
                .filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".java"))
                .forEach(p -> extractMethods(p.toFile(), methods));

        return methods;
    }

    private void extractMethods(File file, Set<String> methods) {
        try {
            List<String> lines = Files.readAllLines(file.toPath());

            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("void") && line.contains("(")) {
                    String name = line.split("\\(")[0].replace("void", "").trim();
                    methods.add(name);
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean matchesTest(ApiEndpoint ep, Set<String> methods) {
        String expected = "test" + capitalize(ep.methodName());

        return methods.stream()
                .anyMatch(m -> m.toLowerCase().contains(expected.toLowerCase()));
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
