package pl.vistula.llm.dto;

import java.util.List;

public record StructuredAnalysis(
        String answer,
        String detectedIntent,
        double confidenceScore,
        List<String> referencedSources
) {}