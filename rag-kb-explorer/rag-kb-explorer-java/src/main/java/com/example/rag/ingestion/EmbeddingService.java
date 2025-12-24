package com.example.rag.ingestion;

import com.example.rag.domain.Chunk;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmbeddingService {
    
    private final EmbeddingModel embeddingModel;
    
    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }
    
    public List<Chunk> embedChunks(List<Chunk> chunks) {
        List<String> texts = chunks.stream()
            .map(Chunk::getText)
            .collect(Collectors.toList());
        
        EmbeddingResponse response = embeddingModel.embedForResponse(texts);
        
        List<float[]> embeddings = response.getResults().stream()
            .map(Embedding::getOutput)
            .toList();
        
        for (int i = 0; i < chunks.size(); i++) {
            Chunk chunk = chunks.get(i);
            float[] embeddingArray = embeddings.get(i);
            List<Float> embedding = new ArrayList<>();
            for (float f : embeddingArray) {
                embedding.add(f);
            }
            chunk.setEmbedding(embedding);
        }
        
        return chunks;
    }
    
    public List<Float> embedText(String text) {
        EmbeddingResponse response = embeddingModel.embedForResponse(List.of(text));
        
        float[] embeddingArray = response.getResults().getFirst().getOutput();
        List<Float> embedding = new ArrayList<>();
        for (float f : embeddingArray) {
            embedding.add(f);
        }
        return embedding;
    }
}

