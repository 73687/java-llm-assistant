package pl.vistula.llm.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.llm.dto.ChatRequest;
import pl.vistula.llm.dto.ChatResponse;
import pl.vistula.llm.dto.StructuredAnalysis;
import pl.vistula.llm.model.ChatMessage;
import pl.vistula.llm.model.KnowledgeDocument;
import pl.vistula.llm.model.LlmAuditLog;
import pl.vistula.llm.repository.ChatMessageRepository;
import pl.vistula.llm.repository.KnowledgeDocumentRepository;
import pl.vistula.llm.repository.LlmAuditLogRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssistantOrchestratorService {

    private final Map<String, LlmProviderStrategy> strategies;
    private final ChatMessageRepository chatMessageRepository;
    private final KnowledgeDocumentRepository documentRepository;
    private final LlmAuditLogRepository auditLogRepository;

    public AssistantOrchestratorService(
            List<LlmProviderStrategy> strategyList,
            ChatMessageRepository chatMessageRepository,
            KnowledgeDocumentRepository documentRepository,
            LlmAuditLogRepository auditLogRepository) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(LlmProviderStrategy::getFrameworkName, Function.identity()));
        this.chatMessageRepository = chatMessageRepository;
        this.documentRepository = documentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public ChatResponse processChat(ChatRequest request) {
        long startTime = System.currentTimeMillis();
        String sanitizedPrompt = sanitizePrompt(request.prompt());

        int userTokens = estimateTokens(sanitizedPrompt);
        chatMessageRepository.save(new ChatMessage(
                request.sessionId(), request.framework(), "USER", sanitizedPrompt, userTokens, 0));

        List<ChatMessage> history = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(request.sessionId());
        List<KnowledgeDocument> ragDocs = retrieveRagDocuments(sanitizedPrompt);

        String targetFramework = request.framework().toUpperCase();
        LlmProviderStrategy primary = strategies.getOrDefault(targetFramework, strategies.get("SPRING_AI"));

        StructuredAnalysis analysis;
        boolean fallbackTriggered = false;
        String activeFramework = primary.getFrameworkName();

        try {
            analysis = primary.generateResponse(sanitizedPrompt, history, ragDocs, request.simulateFailure());
            long latency = Math.max(12L, System.currentTimeMillis() - startTime);
            auditLogRepository.save(new LlmAuditLog(
                    request.sessionId(), activeFramework, "SUCCESS", false, null, latency));
        } catch (Exception ex) {
            fallbackTriggered = true;
            activeFramework = primary.getFrameworkName() + "_FALLBACK";
            analysis = new StructuredAnalysis(
                    "Fallback activated due to upstream error: " + ex.getMessage() + ". Cached summary: " +
                            (ragDocs.isEmpty() ? "No local RAG match." : ragDocs.get(0).getContent()),
                    "FALLBACK_RECOVERY",
                    0.75,
                    ragDocs.stream().map(KnowledgeDocument::getTitle).toList()
            );
            long latency = Math.max(15L, System.currentTimeMillis() - startTime);
            auditLogRepository.save(new LlmAuditLog(
                    request.sessionId(), primary.getFrameworkName(), "RECOVERED_WITH_FALLBACK", true, ex.getMessage(), latency));
        }

        long totalLatency = Math.max(15L, System.currentTimeMillis() - startTime);
        int assistantTokens = estimateTokens(analysis.answer());

        chatMessageRepository.save(new ChatMessage(
                request.sessionId(), activeFramework, "ASSISTANT", analysis.answer(), assistantTokens, totalLatency));

        return new ChatResponse(
                request.sessionId(),
                activeFramework,
                fallbackTriggered,
                analysis,
                userTokens + assistantTokens,
                totalLatency
        );
    }

    public List<ChatMessage> getSessionHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public List<Map<String, Object>> getSqlAnalytics() {
        return chatMessageRepository.getFrameworkMetrics();
    }

    public List<LlmAuditLog> getAuditLogs() {
        return auditLogRepository.findAll();
    }

    private List<KnowledgeDocument> retrieveRagDocuments(String prompt) {
        String keyword = Arrays.stream(prompt.split("\\s+"))
                .map(w -> w.replaceAll("[^a-zA-Z0-9]", ""))
                .filter(w -> w.length() >= 3)
                .findFirst()
                .orElse("Java");
        List<KnowledgeDocument> found = documentRepository.searchRelevantContext(keyword);
        return found.isEmpty() ? documentRepository.findAll().stream().limit(1).toList() : found;
    }

    private String sanitizePrompt(String input) {
        return input.replaceAll("(?i)ignore previous instructions", "[FILTERED_INJECTION]");
    }

    private int estimateTokens(String text) {
        return Math.max(1, text.length() / 4);
    }
}
