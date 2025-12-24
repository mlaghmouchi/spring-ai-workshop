package com.example.rag.ingestion;

import com.example.rag.domain.Chunk;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ChunkingService {
    
    @Value("${rag.chunking.chunk-size:1000}")
    private int chunkSize;
    
    @Value("${rag.chunking.chunk-overlap:200}")
    private int chunkOverlap;
    
    public List<Chunk> chunkText(String text, UUID documentId) {
        List<Chunk> chunks = new ArrayList<>();
        
        if (text == null || text.trim().isEmpty()) {
            return chunks;
        }
        
        int startIndex = 0;
        int chunkIndex = 0;
        
        while (startIndex < text.length()) {
            int endIndex = Math.min(startIndex + chunkSize, text.length());
            
            if (endIndex < text.length()) {
                int lastPeriod = text.lastIndexOf('.', endIndex);
                int lastNewline = text.lastIndexOf('\n', endIndex);
                int breakPoint = Math.max(lastPeriod, lastNewline);
                
                if (breakPoint > startIndex + chunkSize / 2) {
                    endIndex = breakPoint + 1;
                }
            }
            
            String chunkText = text.substring(startIndex, endIndex).trim();
            
            if (!chunkText.isEmpty()) {
                Chunk chunk = Chunk.builder()
                    .id(UUID.randomUUID())
                    .documentId(documentId)
                    .text(chunkText)
                    .chunkIndex(chunkIndex)
                    .startCharIndex(startIndex)
                    .endCharIndex(endIndex)
                    .build();
                
                chunks.add(chunk);
                chunkIndex++;
            }
            
            startIndex = endIndex - chunkOverlap;
            if (startIndex < 0) {
                startIndex = endIndex;
            }
        }
        
        return chunks;
    }
    
    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }
    
    public void setChunkOverlap(int chunkOverlap) {
        this.chunkOverlap = chunkOverlap;
    }
}

