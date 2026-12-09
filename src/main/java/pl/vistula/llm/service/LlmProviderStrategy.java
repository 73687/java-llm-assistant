package pl.vistula.llm.service;

import pl.vistula.llm.dto.StructuredAnalysis;
import pl.vistula.llm.model.ChatMessage;
import pl.vistula.llm.model.KnowledgeDocument;
import java.util.List;

public interface LlmProviderStrategy {
    String getFrameworkName();
    StructuredAnalysis generateResponse(String prompt, List<ChatMessage> history, List<KnowledgeDocument> ragDocs, boolean simulateFailure);
}