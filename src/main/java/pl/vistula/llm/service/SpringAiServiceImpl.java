package pl.vistula.llm.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.vistula.llm.dto.StructuredAnalysis;
import pl.vistula.llm.model.ChatMessage;
import pl.vistula.llm.model.KnowledgeDocument;
import java.util.List;

@Service
public class SpringAiServiceImpl implements LlmProviderStrategy {

    @Value("${llm.mode:mock}")
    private String mode;

    @Override
    public String getFrameworkName() {
        return "SPRING_AI";
    }

    @Override
    public StructuredAnalysis generateResponse(String prompt, List<ChatMessage> history, List<KnowledgeDocument> ragDocs, boolean simulateFailure) {
        if (simulateFailure) {
            throw new RuntimeException("Simulated 429 Too Many Requests from Upstream LLM Provider in Spring AI Advisor");
        }

        List<String> sources = ragDocs.stream().map(KnowledgeDocument::getTitle).toList();
        String contextSummary = ragDocs.isEmpty()
                ? "General Java AI Knowledge"
                : ragDocs.get(0).getContent();

        String answer = String.format(
                "[Spring AI ChatClient | History turns: %d] Based on '%s': %s",
                history.size(),
                sources.isEmpty() ? "Base Model" : String.join(", ", sources),
                contextSummary
        );

        return new StructuredAnalysis(
                answer,
                detectIntent(prompt),
                0.94,
                sources
        );
    }

    private String detectIntent(String prompt) {
        String lower = prompt.toLowerCase();
        if (lower.contains("sql") || lower.contains("database")) return "DATA_ARCHITECTURE";
        if (lower.contains("security") || lower.contains("injection")) return "SECURITY_AUDIT";
        return "TECHNICAL_EXPLANATION";
    }
}