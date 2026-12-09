package pl.vistula.llm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.vistula.llm.model.ChatMessage;
import java.util.List;
import java.util.Map;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(String sessionId);

    @Query(value = "SELECT framework AS framework, " +
                   "COUNT(*) AS totalMessages, " +
                   "COALESCE(SUM(tokens_used), 0) AS totalTokens, " +
                   "ROUND(AVG(latency_ms), 2) AS avgLatencyMs " +
                   "FROM chat_messages " +
                   "WHERE role = 'ASSISTANT' " +
                   "GROUP BY framework", nativeQuery = true)
    List<Map<String, Object>> getFrameworkMetrics();
}
