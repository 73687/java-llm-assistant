package pl.vistula.llm.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.vistula.llm.dto.ChatRequest;
import pl.vistula.llm.dto.ChatResponse;
import pl.vistula.llm.model.ChatMessage;
import pl.vistula.llm.model.LlmAuditLog;
import pl.vistula.llm.service.AssistantOrchestratorService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/assistant")
@Tag(name = "LLM Assistant Controller", description = "Endpoints for Spring AI & LangChain4j interaction, SQL RAG, and Analytics")
public class AssistantController {

    private final AssistantOrchestratorService orchestratorService;

    public AssistantController(AssistantOrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Send prompt to Spring AI or LangChain4j with SQL RAG & Fallback")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(orchestratorService.processChat(request));
    }

    @GetMapping("/history/{sessionId}")
    @Operation(summary = "Get persisted SQL chat history for a session")
    public ResponseEntity<List<ChatMessage>> history(@PathVariable String sessionID) {
        return ResponseEntity.ok(orchestratorService.getSessionHistory(sessionID));
    }

    @GetMapping("/analytics")
    @Operation(summary = "Run SQL aggregation comparing Spring AI vs LangChain4j tokens and latency")
    public ResponseEntity<List<Map<String, Object>>> analytics() {
        return ResponseEntity.ok(orchestratorService.getSqlAnalytics());
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Inspect resilience & fallback execution logs")
    public ResponseEntity<List<LlmAuditLog>> auditLogs() {
        return ResponseEntity.ok(orchestratorService.getAuditLogs());
    }
}
