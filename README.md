# Team Project – IT: Technical Presentation (Topic A15)
## [AI] Building LLM-Powered Applications in Java: Spring AI vs. LangChain4j

**Authors (Student IDs):**
* **73399** – Architecture Design, Spring AI vs. LangChain4j Comparative Analysis, SQL Database Schema & Analytics Queries, Slides & Narration (Part 1: 00:00–60:00).
* **73687** – Core Orchestration Implementation, Resilience & Fallback Patterns, Integration Testing, Live Swagger UI Demo & Code Walkthrough (Part 2: 60:00–120:00).

---

### Submission Links
* **GitHub Repository URL:** `https://github.com/vistula-team-project-73399/java-llm-assistant`
* **YouTube Recording URL (120+ min):** `[https://youtu.be/YOUR_VIDEO_ID](https://youtu.be/Slnv9NREwIY?si=xWiS7NZF_E73ubzD)`
* **Editable PowerPoint (.pptx) URL:** `https://github.com/73687/java-llm-assistant/blob/main/presentation.pptx`

---

### Learning Objectives
1. Understand architectural patterns for integrating Large Language Models (LLMs) into enterprise Java 21 / Spring Boot 3.4 applications.
2. Compare design tradeoffs between **Spring AI** (portable `ChatClient` & `Advisors`) and **LangChain4j** (declarative `AiServices` proxies & strict Java Record structured outputs).
3. Implement persistent conversation memory, SQL-based Retrieval-Augmented Generation (RAG), and token/latency analytics using relational SQL (`schema.sql`, `data.sql`, JPA native queries).
4. Engineer production resilience patterns (prompt sanitization, timeout handling, and deterministic fallback recovery) verified via automated integration tests.

---

### Presentation Outline (120 Minutes)
* **00:00 – 20:00 | Module 1 (ID: 73399):** Introduction, Student IDs, Evolution of AI in the JVM Ecosystem, LLM Interaction Lifecycle.
* **20:00 – 40:00 | Module 2 (ID: 73399):** Deep Dive & Tradeoffs: Spring AI vs. LangChain4j (Abstractions, Memory, Structured Outputs, RAG Pipelines).
* **40:00 – 60:00 | Module 3 (ID: 73399):** Practical SQL Persistence & Telemetry (`knowledge_documents`, `chat_messages`, `llm_audit_logs`, Native SQL Aggregation).
* **60:00 – 85:00 | Module 4 (ID: 73687):** Code Walkthrough in IntelliJ IDEA: Strategy Pattern, Orchestrator, Security Sanitization & Resilience Fallback.
* **85:00 – 100:00 | Module 5 (ID: 73687):** Automated Verification of Non-Deterministic Systems (JUnit 5 + MockMvc Integration Tests).
* **100:00 – 120:00 | Module 6 (ID: 73687 & 73399):** Live Demonstration via Swagger UI, Failure Simulation, SQL Analytics Verification & Conclusion.

---

### Prerequisites & Running the Application
* **Prerequisites:** Java 21 (JDK 21), Maven 3.9+ (or IntelliJ IDEA Maven runner). Runs out-of-the-box in deterministic `mock` mode without paid API keys.
* **Run Tests:** `mvn test`
* **Start Server:** `mvn spring-boot:run`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **H2 SQL Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/llm_assistant_db`, User: `sa`, Password: empty)

---

### References
1. Spring AI Reference Documentation – https://docs.spring.io/spring-ai/reference/
2. LangChain4j Official Documentation – https://docs.langchain4j.dev/
3. OpenJDK Project Loom (JEP 444) – https://openjdk.org/jeps/444
4. OWASP Top 10 for LLM Applications – https://owasp.org/www-project-top-10-for-large-language-model-applications/
