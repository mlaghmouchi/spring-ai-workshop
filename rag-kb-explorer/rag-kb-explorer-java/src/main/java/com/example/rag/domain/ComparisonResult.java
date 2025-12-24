package com.example.rag.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonResult {
    
    private QueryResult springAiAnswer;
    private QueryResult langChain4jAnswer;
    private List<QueryResult.RetrievedChunk> retrievedChunksSpring;
    private List<QueryResult.RetrievedChunk> retrievedChunksLangChain;
    private ComparisonMetrics metrics;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComparisonMetrics {
        private Double averageConfidenceSpring;
        private Double averageConfidenceLangChain;
        private Integer chunksRetrievedSpring;
        private Integer chunksRetrievedLangChain;
        private Long processingTimeSpring;
        private Long processingTimeLangChain;
        private Integer answerLengthSpring;
        private Integer answerLengthLangChain;
    }
}

