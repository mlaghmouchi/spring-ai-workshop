package com.example.rag.comparison;

import com.example.rag.domain.ComparisonResult;
import com.example.rag.domain.QueryResult;
import com.example.rag.rag.RagService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AnswerComparisonService {
    
    private final RagService springAiRagService;
    private final RagService langChainRagService;
    
    public AnswerComparisonService(
            @Qualifier("springAiRagService") RagService springAiRagService,
            @Qualifier("langChainRagService") RagService langChainRagService) {
        this.springAiRagService = springAiRagService;
        this.langChainRagService = langChainRagService;
    }
    
    public ComparisonResult compareAnswers(String question, int topK) {
        return compareAnswers(question, topK, null);
    }
    
    public ComparisonResult compareAnswers(String question, int topK, UUID documentId) {
        // Get answers from both frameworks
        QueryResult springResult = documentId != null 
            ? springAiRagService.ask(question, topK, documentId)
            : springAiRagService.ask(question, topK);
        QueryResult langChainResult = documentId != null
            ? langChainRagService.ask(question, topK, documentId)
            : langChainRagService.ask(question, topK);
        
        // Build comparison metrics
        ComparisonResult.ComparisonMetrics metrics = ComparisonResult.ComparisonMetrics.builder()
            .averageConfidenceSpring(springResult.getConfidenceScore())
            .averageConfidenceLangChain(langChainResult.getConfidenceScore())
            .chunksRetrievedSpring(springResult.getRetrievedChunks() != null ? 
                springResult.getRetrievedChunks().size() : 0)
            .chunksRetrievedLangChain(langChainResult.getRetrievedChunks() != null ? 
                langChainResult.getRetrievedChunks().size() : 0)
            .processingTimeSpring(springResult.getProcessingTimeMs())
            .processingTimeLangChain(langChainResult.getProcessingTimeMs())
            .answerLengthSpring(springResult.getAnswer() != null ? 
                springResult.getAnswer().length() : 0)
            .answerLengthLangChain(langChainResult.getAnswer() != null ? 
                langChainResult.getAnswer().length() : 0)
            .build();
        
        return ComparisonResult.builder()
            .springAiAnswer(springResult)
            .langChain4jAnswer(langChainResult)
            .retrievedChunksSpring(springResult.getRetrievedChunks())
            .retrievedChunksLangChain(langChainResult.getRetrievedChunks())
            .metrics(metrics)
            .build();
    }
    
    public ComparisonResult compareAnswers(String question) {
        return compareAnswers(question, 5);
    }
}

