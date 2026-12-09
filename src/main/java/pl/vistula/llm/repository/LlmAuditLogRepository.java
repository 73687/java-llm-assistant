package pl.vistula.llm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.vistula.llm.model.LlmAuditLog;

public interface LlmAuditLogRepository extends JpaRepository<LlmAuditLog, Long> {
}