package pl.vistula.llm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "session_id")
    private String sessionId;
    private String framework;
    private String role;
    @Column(columnDefinition = "TEXT")
    private String content;
    @Column(name = "tokens_used")
    private int tokensUsed;
    @Column(name = "latency_ms")
    private long latencyMs;
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public ChatMessage() {}

    public ChatMessage(String sessionId, String framework, String role, String content, int tokensUsed, long latencyMs) {
        this.sessionId = sessionId;
        this.framework = framework;
        this.role = role;
        this.content = content;
        this.tokensUsed = tokensUsed;
        this.latencyMs = latencyMs;
    }

    public Long getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getFramework() { return framework; }
    public String getRole() { return role; }
    public String getContent() { return content; }
    public int getTokensUsed() { return tokensUsed; }
    public long getLatencyMs() { return latencyMs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}