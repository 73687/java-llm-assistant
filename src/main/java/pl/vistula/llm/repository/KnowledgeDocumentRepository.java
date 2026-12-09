package pl.vistula.llm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.vistula.llm.model.KnowledgeDocument;
import java.util.List;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {
    @Query("SELECT d FROM KnowledgeDocument d WHERE LOWER(d.content) LIKE LOWER(CONCAT('%', :term, '%')) OR LOWER(d.keywords) LIKE LOWER(CONCAT('%', :term, '%'))")
    List<KnowledgeDocument> searchRelevantContext(@Param("term") String term);
}