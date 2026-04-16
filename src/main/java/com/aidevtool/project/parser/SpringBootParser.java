package com.aidevtool.project.parser;

import com.aidevtool.project.model.ApiEndpoint;
import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.Language;
import com.aidevtool.project.model.Param;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.AnnotationExpr;

import java.io.File;
import java.util.*;

public class SpringBootParser implements CodeParser {

    @Override
    public List<ClassMetadata> extractMetadata(File sourceFile) throws Exception {

        List<ClassMetadata> metadataList = new ArrayList<>();
        CompilationUnit cu = StaticJavaParser.parse(sourceFile);
        List<String> fileImports = cu.getImports().stream()
                .map(i -> i.getNameAsString())
                .toList();

        cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {

            if (!isRestController(clazz))
                return;

            String className = clazz.getNameAsString();
            String packageName = cu.getPackageDeclaration()
                    .map(pd -> pd.getNameAsString())
                    .orElse("");

            // NEW: Extract class-level dependencies for Mockito
            List<String> injectedDependencies = extractInjectedDependencies(clazz);
            Map<String, String> methodSourceCodes = new HashMap<>();
            List<ApiEndpoint> endpoints = new ArrayList<>();
            clazz.findAll(MethodDeclaration.class).forEach(method -> {

                Optional<AnnotationExpr> mappingAnnotation = getMappingAnnotation(method);

                if (mappingAnnotation.isEmpty())
                    return;
                String methodName = method.getNameAsString();
                String httpMethod = extractHttpMethod(mappingAnnotation.get());
                String route = extractRoute(mappingAnnotation.get());

                List<Param> params = extractParams(method);
                List<String> validations = extractValidations(method);
                List<String> security = extractSecurity(clazz, method);
                String returnType = method.getTypeAsString();

                String sourceCode = method.getBody().map(block -> block.toString()).orElse("{}");
                methodSourceCodes.put(methodName, sourceCode);

                endpoints.add(new ApiEndpoint(
                        className,
                        method.getNameAsString(),
                        httpMethod,
                        route,
                        params,
                        returnType,
                        validations,
                        security,
                        packageName));
            });
            metadataList.add(new ClassMetadata(
                    className, packageName, fileImports, injectedDependencies, methodSourceCodes, endpoints));
        });

        return metadataList;
    }

    private List<String> extractInjectedDependencies(ClassOrInterfaceDeclaration clazz) {
        List<String> dependencies = new ArrayList<>();
        clazz.getFields().forEach(field -> {
            boolean isAutowired = field.getAnnotations().stream()
                    .anyMatch(a -> a.getNameAsString().equals("Autowired"));
            boolean isFinal = field.isFinal();

            if (isAutowired || isFinal) {
                String type = field.getVariable(0).getTypeAsString();
                String name = field.getVariable(0).getNameAsString();
                dependencies.add(type + " " + name);
            }
        });
        return dependencies;
    }

    private boolean isRestController(ClassOrInterfaceDeclaration clazz) {
        return clazz.getAnnotations().stream()
                .anyMatch(a -> {
                    String name = a.getNameAsString();
                    return name.equals("RestController") || name.equals("Controller");
                });
    }

    private Optional<AnnotationExpr> getMappingAnnotation(MethodDeclaration method) {
        return method.getAnnotations().stream()
                .filter(a -> a.getNameAsString().endsWith("Mapping"))
                .findFirst();
    }

    private String extractHttpMethod(AnnotationExpr annotation) {
        String name = annotation.getNameAsString();
        return switch (name) {
            case "GetMapping" -> "GET";
            case "PostMapping" -> "POST";
            case "PutMapping" -> "PUT";
            case "DeleteMapping" -> "DELETE";
            case "PatchMapping" -> "PATCH";
            default -> "UNKNOWN";
        };
    }

    private String extractRoute(AnnotationExpr annotation) {
        try {
            if (annotation.isSingleMemberAnnotationExpr()) {
                return annotation.asSingleMemberAnnotationExpr()
                        .getMemberValue().toString().replace("\"", "");
            }
            if (annotation.isNormalAnnotationExpr()) {
                return annotation.asNormalAnnotationExpr().getPairs().stream()
                        .filter(p -> p.getNameAsString().equals("value") || p.getNameAsString().equals("path"))
                        .map(p -> p.getValue().toString().replace("\"", ""))
                        .findFirst()
                        .orElse("/");
            }
        } catch (Exception e) {
            return "/";
        }
        return "/";
    }

    private List<Param> extractParams(MethodDeclaration method) {
        List<Param> params = new ArrayList<>();
        method.getParameters().forEach(p -> {
            boolean isPathVar = hasAnnotation(p, "PathVariable");
            boolean isRequestBody = hasAnnotation(p, "RequestBody");
            boolean isRequestParam = hasAnnotation(p, "RequestParam");
            params.add(new Param(p.getNameAsString(), p.getType().asString(), isPathVar, isRequestBody, isRequestParam,
                    true));
        });
        return params;
    }

    private List<String> extractValidations(MethodDeclaration method) {
        List<String> validations = new ArrayList<>();
        method.getParameters().forEach(p -> {
            p.getAnnotations().forEach(a -> {
                String name = a.getNameAsString();
                if (List.of("NotNull", "NotBlank", "Size", "Min", "Max", "Valid").contains(name)) {
                    validations.add(name);
                }
            });
        });
        return validations;
    }

    private List<String> extractSecurity(ClassOrInterfaceDeclaration clazz, MethodDeclaration method) {
        List<String> security = new ArrayList<>();
        method.getAnnotations().forEach(a -> {
            if (List.of("PreAuthorize", "Secured", "RolesAllowed").contains(a.getNameAsString())) {
                security.add(a.getNameAsString());
            }
        });
        clazz.getAnnotations().forEach(a -> {
            if (List.of("PreAuthorize", "Secured", "RolesAllowed").contains(a.getNameAsString())) {
                security.add(a.getNameAsString());
            }
        });
        return security;
    }

    private boolean hasAnnotation(Parameter p, String annotationName) {
        return p.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals(annotationName));
    }

    @Override
    public boolean supports(File file) {
        return file.getName().endsWith(".java");
    }

    @Override
    public Language language() {
        return Language.JAVA;
    }
}
