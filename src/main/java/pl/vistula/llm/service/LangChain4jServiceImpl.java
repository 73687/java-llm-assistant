package pl.vistula.llm.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.vistula.llm.dto.StructuredAnalysis;
import pl.vistula.llm.model.ChatMessage;
import pl.vistula.llm.model.KnowledgeDocument;
import java.time.Duration;
import java.util.List;

@Service
public class LangChain4jServiceImpl implements LlmProviderStrategy {

    @Value("${llm.mode:mock}")
    private String mode;

    @Value("${llm.openai.api-key:demo-key}")
    private String apiKey;

    @Value("${llm.openai.model:gpt-4o-mini}")
    private String modelName;

    @Override
    public String getFrameworkName() {
        return "LANGCHAIN4J";
    }

    @Override
    public StructuredAnalysis generateResponse(String prompt, List<ChatMessage> history, List<KnowledgeDocument> ragDocs, boolean simulateFailure) {
        if (simulateFailure) {
            throw new RuntimeException("Simulated ReadTimeoutException in LangChain4j AiServices Proxy");
        }

        List<String> sources = ragDocs.stream().map(KnowledgeDocument::getTitle).toList();

        if ("openai".equalsIgnoreCase(mode) && !"demo-key".equals(apiKey)) {
            ChatLanguageModel model = OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(modelName)
                    .timeout(Duration.ofSeconds(15))
                    .build();
            String rawReply = model.generate("Context: " + sources + "\nQuestion: " + prompt);
            return new StructuredAnalysis(rawReply, "LIVE_LLM_QUERY", 0.98, sources);
        }

        String contextSnippet = ragDocs.isEmpty()
                ? "LangChain4j AiServices dynamically binds Java interfaces to LLM prompts."
                : ragDocs.get(0).getContent();

        String answer = String.format(
                "[LangChain4j AiServices | Memory messages: %d] Synthesized answer: %s",
                history.size(),
                contextSnippet
        );

        return new StructuredAnalysis(
                answer,
                "DECLARATIVE_AI_SERVICE",
                0.96,
                sources
        );
    }
}