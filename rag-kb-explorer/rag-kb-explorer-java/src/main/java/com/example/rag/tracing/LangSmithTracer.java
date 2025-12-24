package com.example.rag.tracing;

import com.example.rag.config.LangSmithConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class LangSmithTracer {
    
    private static final Logger logger = LoggerFactory.getLogger(LangSmithTracer.class);
    private static final String LANGSMITH_API_BASE = "https://api.smith.langchain.com";
    
    private final LangSmithConfig.LangSmithProperties properties;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public LangSmithTracer(LangSmithConfig.LangSmithProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newHttpClient();
        
        if (properties.enabled() && !properties.apiKey().isEmpty()) {
            logger.info("LangSmith tracing enabled for project: '{}'", properties.project());
            logger.info("Make sure the project name matches exactly in LangSmith Studio (case-sensitive)");
        }
    }
    
    public void traceRagQuery(String query, String answer, long processingTime, String framework) {
        if (!properties.enabled() || properties.apiKey().isEmpty()) {
            return;
        }
        
        try {
            String runId = UUID.randomUUID().toString();
            long startTime = Instant.now().toEpochMilli();
            long endTime = startTime + processingTime;
            
            Map<String, Object> runData = new HashMap<>();
            runData.put("id", runId);
            runData.put("name", "rag_query_" + framework);
            runData.put("run_type", "chain");
            runData.put("start_time", startTime);
            runData.put("end_time", endTime);
            runData.put("extra", Map.of(
                "framework", framework,
                "processingTimeMs", processingTime,
                "query", query,
                "answer", answer
            ));
            runData.put("inputs", Map.of("query", query));
            runData.put("outputs", Map.of("answer", answer));
            runData.put("project_name", properties.project());
            
            sendToLangSmith("/runs", runData);
            
            logger.debug("LangSmith trace sent for RAG query: {}", runId);
        } catch (Exception e) {
            logger.warn("Failed to send trace to LangSmith: {}", e.getMessage());
        }
    }
    
    public void traceChunking(String documentId, int chunkCount, long processingTime) {
        if (!properties.enabled() || properties.apiKey().isEmpty()) {
            return;
        }
        
        try {
            String runId = UUID.randomUUID().toString();
            long startTime = Instant.now().toEpochMilli();
            long endTime = startTime + processingTime;
            
            Map<String, Object> runData = new HashMap<>();
            runData.put("id", runId);
            runData.put("name", "document_chunking");
            runData.put("run_type", "tool");
            runData.put("start_time", startTime);
            runData.put("end_time", endTime);
            runData.put("extra", Map.of(
                "documentId", documentId,
                "chunkCount", chunkCount,
                "processingTimeMs", processingTime
            ));
            runData.put("inputs", Map.of("documentId", documentId));
            runData.put("outputs", Map.of("chunkCount", chunkCount));
            runData.put("project_name", properties.project());
            
            sendToLangSmith("/runs", runData);
            logger.debug("LangSmith trace sent for chunking: {}", runId);
        } catch (Exception e) {
            logger.warn("Failed to send chunking trace to LangSmith: {}", e.getMessage());
        }
    }
    
    public void traceEmbedding(String documentId, int embeddingCount, long processingTime) {
        if (!properties.enabled() || properties.apiKey().isEmpty()) {
            return;
        }
        
        try {
            String runId = UUID.randomUUID().toString();
            long startTime = Instant.now().toEpochMilli();
            long endTime = startTime + processingTime;
            
            Map<String, Object> runData = new HashMap<>();
            runData.put("id", runId);
            runData.put("name", "document_embedding");
            runData.put("run_type", "embedding");
            runData.put("start_time", startTime);
            runData.put("end_time", endTime);
            runData.put("extra", Map.of(
                "documentId", documentId,
                "embeddingCount", embeddingCount,
                "processingTimeMs", processingTime
            ));
            runData.put("inputs", Map.of("documentId", documentId));
            runData.put("outputs", Map.of("embeddingCount", embeddingCount));
            runData.put("project_name", properties.project());
            
            sendToLangSmith("/runs", runData);
            logger.debug("LangSmith trace sent for embedding: {}", runId);
        } catch (Exception e) {
            logger.warn("Failed to send embedding trace to LangSmith: {}", e.getMessage());
        }
    }
    
    public void traceRetrieval(String query, int retrievedChunks, long processingTime) {
        if (!properties.enabled() || properties.apiKey().isEmpty()) {
            return;
        }
        
        try {
            String runId = UUID.randomUUID().toString();
            long startTime = Instant.now().toEpochMilli();
            long endTime = startTime + processingTime;
            
            Map<String, Object> runData = new HashMap<>();
            runData.put("id", runId);
            runData.put("name", "vector_retrieval");
            runData.put("run_type", "retriever");
            runData.put("start_time", startTime);
            runData.put("end_time", endTime);
            runData.put("extra", Map.of(
                "query", query,
                "retrievedChunks", retrievedChunks,
                "processingTimeMs", processingTime
            ));
            runData.put("inputs", Map.of("query", query));
            runData.put("outputs", Map.of("retrievedChunks", retrievedChunks));
            runData.put("project_name", properties.project());
            
            sendToLangSmith("/runs", runData);
            logger.debug("LangSmith trace sent for retrieval: {}", runId);
        } catch (Exception e) {
            logger.warn("Failed to send retrieval trace to LangSmith: {}", e.getMessage());
        }
    }
    
    private void sendToLangSmith(String endpoint, Map<String, Object> data) throws IOException, InterruptedException {
        String projectName = properties.project();
        String baseUrl = LANGSMITH_API_BASE + endpoint;
        
        String url = baseUrl + "?project=" + java.net.URLEncoder.encode(projectName, java.nio.charset.StandardCharsets.UTF_8);
        
        if (!data.containsKey("project_name") && !projectName.isEmpty()) {
            data.put("project_name", projectName);
        }
        
        logger.debug("Sending trace to LangSmith project: {} (URL: {})", projectName, url);
        
        String jsonBody = objectMapper.writeValueAsString(data);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("x-api-key", properties.apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            logger.debug("Successfully sent trace to LangSmith project '{}': {}", projectName, response.statusCode());
        } else {
            logger.warn("LangSmith API returned status {} for project '{}': {}", 
                response.statusCode(), projectName, response.body());
        }
    }
    
    public void ensureProjectExists() {
        if (!properties.enabled() || properties.apiKey().isEmpty()) {
            return;
        }
        
        try {
            logger.info("Using LangSmith project: {}", properties.project());
        } catch (Exception e) {
            logger.warn("Could not verify LangSmith project: {}", e.getMessage());
        }
    }
}

