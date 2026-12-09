package pl.vistula.llm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Java LLM-Powered Assistant API (Topic A15)")
                        .version("1.0.0")
                        .description("Comparison of Spring AI vs LangChain4j with SQL RAG, Audit Logs, and Fallback Resilience. Authors: 73399, 73687"));
    }
}