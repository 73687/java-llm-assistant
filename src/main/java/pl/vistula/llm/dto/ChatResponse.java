package pl.vistula.llm.dto;

public record ChatResponse(
        String sessionId,
        String frameworkUsed,
        boolean fallbackTriggered,
        StructuredAnalysis analysis,
        int tokensUsed,
        long latencyMs
) {}