package com.example.rag.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chunk {
    
    private UUID id;
    private UUID documentId;
    private String text;
    private Integer chunkIndex;
    private Integer startCharIndex;
    private Integer endCharIndex;
    private List<Float> embedding;
    private Double similarityScore;
    private String metadata;
}

