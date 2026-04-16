package com.aidevtool.project.parser;

import com.aidevtool.project.model.ClassMetadata;
import com.aidevtool.project.model.Language;

import java.util.List;

public record ParseResult(Language language, List<ClassMetadata> metadataList) {
}
