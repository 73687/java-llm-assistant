package pl.vistula.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.vistula.llm.dto.ChatRequest;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AssistantIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldProcessSpringAiRequestWithSqlRag() throws Exception {
        ChatRequest req = new ChatRequest("test-session-1", "Explain Spring AI architecture", "SPRING_AI", false);

        mockMvc.perform(post("/api/v1/assistant/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.frameworkUsed").value("SPRING_AI"))
                .andExpect(jsonPath("$.fallbackTriggered").value(false))
                .andExpect(jsonPath("$.analysis.referencedSources", hasItem("Spring AI Architecture")));
    }

    @Test
    void shouldTriggerFallbackOnSimulatedUpstreamFailure() throws Exception {
        ChatRequest req = new ChatRequest("test-session-2", "Explain LangChain4j", "LANGCHAIN4J", true);

        mockMvc.perform(post("/api/v1/assistant/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fallbackTriggered").value(true))
                .andExpect(jsonPath("$.analysis.detectedIntent").value("FALLBACK_RECOVERY"));
    }

    @Test
    void shouldReturnSqlAnalyticsMetrics() throws Exception {
        mockMvc.perform(get("/api/v1/assistant/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }
}