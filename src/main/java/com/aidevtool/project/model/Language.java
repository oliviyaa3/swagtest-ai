package com.aidevtool.project.model;

public enum Language {

    JAVA(".java", "src/test/java"),
    PYTHON(".py", "tests"),
    NODEJS(".js", "__tests__");

    private final String fileExtension;
    private final String testDir;

    Language(String fileExtension, String testDir) {
        this.fileExtension = fileExtension;
        this.testDir = testDir;
    }

    public String fileExtension() {
        return fileExtension;
    }

    public String testDir() {
        return testDir;
    }
}
