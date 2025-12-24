package com.example.rag.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChunkingConfig {
    
    @Value("${rag.chunking.chunk-size:1000}")
    private int chunkSize;
    
    @Value("${rag.chunking.chunk-overlap:200}")
    private int chunkOverlap;
    
    @Value("${rag.chunking.strategy:fixed}")
    private String strategy;
    
    public int getChunkSize() {
        return chunkSize;
    }
    
    public int getChunkOverlap() {
        return chunkOverlap;
    }
    
    public String getStrategy() {
        return strategy;
    }
}

