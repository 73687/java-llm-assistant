package pl.vistula.llm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "llm_audit_logs")
public class LlmAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "session_id")
    private String sessionId;
    private String framework;
    private String status;
    @Column(name = "fallback_triggered")
    private boolean fallbackTriggered;
    @Column(name = "error_message")
    private String errorMessage;
    @Column(name = "latency_ms")
    private long latencyMs;
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public LlmAuditLog() {}

    public LlmAuditLog(String sessionId, String framework, String status, boolean fallbackTriggered, String errorMessage, long latencyMs) {
        this.sessionId = sessionId;
        this.framework = framework;
        this.status = status;
        this.fallbackTriggered = fallbackTriggered;
        this.errorMessage = errorMessage;
        this.latencyMs = latencyMs;
    }

    public Long getId() { return id; }
    public String getFramework() { return framework; }
    public String getStatus() { return status; }
    public boolean isFallbackTriggered() { return fallbackTriggered; }
    public long getLatencyMs() { return latencyMs; }
}