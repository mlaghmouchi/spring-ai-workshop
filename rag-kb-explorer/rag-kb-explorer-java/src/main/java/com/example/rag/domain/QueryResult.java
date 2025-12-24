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
public class QueryResult {
    
    private String answer;
    private List<RetrievedChunk> retrievedChunks;
    private Double confidenceScore;
    private String modelUsed;
    private Long processingTimeMs;
    private Integer tokensUsed;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RetrievedChunk {
        private String chunkId;
        private String text;
        private Double similarityScore;
        private String documentId;
        private String documentName;
        private Integer chunkIndex;
        private Integer startCharIndex;
        private Integer endCharIndex;
    }
}

