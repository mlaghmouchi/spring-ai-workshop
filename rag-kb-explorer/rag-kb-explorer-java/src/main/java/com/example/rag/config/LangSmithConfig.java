package com.example.rag.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangSmithConfig {
    
    @Value("${langsmith.api-key:}")
    private String apiKey;
    
    @Value("${langsmith.project:rag-kb-explorer}")
    private String project;
    
    @Value("${langsmith.enabled:false}")
    private boolean enabled;
    
    @Bean
    public LangSmithProperties langSmithProperties() {
        return new LangSmithProperties(apiKey, project, enabled);
    }
    
    public record LangSmithProperties(
        String apiKey,
        String project,
        boolean enabled
    ) {}
}

