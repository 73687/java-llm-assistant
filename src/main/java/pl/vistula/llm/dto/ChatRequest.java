package pl.vistula.llm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Session ID cannot be empty")
        String sessionId,

        @NotBlank(message = "Prompt cannot be empty")
        @Size(max = 2000, message = "Prompt exceeds maximum safe length of 2000 characters")
        String prompt,

        String framework, // "SPRING_AI" or "LANGCHAIN4J"
        boolean simulateFailure // Used to demonstrate resilience & fallback during demo
) {
    public ChatRequest {
        if (framework == null || framework.isBlank()) {
            framework = "SPRING_AI";
        }
    }
}