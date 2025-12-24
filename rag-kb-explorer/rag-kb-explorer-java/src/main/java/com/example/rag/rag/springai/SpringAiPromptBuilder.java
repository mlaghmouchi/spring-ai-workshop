package com.example.rag.rag.springai;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SpringAiPromptBuilder {
    
    private static final String SYSTEM_PROMPT = """
        You are a helpful assistant that answers questions based on the provided context.
        Use only the information from the context to answer the question.
        If the context doesn't contain enough information to answer the question, say so.
        Be concise and accurate in your responses.
        """;
    
    public String buildPrompt(String question, List<String> contextChunks) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(SYSTEM_PROMPT).append("\n\n");
        prompt.append("Context:\n");
        
        for (int i = 0; i < contextChunks.size(); i++) {
            prompt.append(String.format("[%d] %s\n\n", i + 1, contextChunks.get(i)));
        }
        
        prompt.append("\nQuestion: ").append(question).append("\n\n");
        prompt.append("Answer:");
        
        return prompt.toString();
    }
    
    public String buildPromptWithMetadata(String question, List<ContextChunk> contextChunks) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(SYSTEM_PROMPT).append("\n\n");
        prompt.append("Context:\n");
        
        for (int i = 0; i < contextChunks.size(); i++) {
            ContextChunk chunk = contextChunks.get(i);
            prompt.append(String.format("[%d] (Document: %s, Chunk %d)\n%s\n\n", 
                i + 1, 
                chunk.documentName(), 
                chunk.chunkIndex(),
                chunk.text()));
        }
        
        prompt.append("\nQuestion: ").append(question).append("\n\n");
        prompt.append("Answer:");
        
        return prompt.toString();
    }
    
    public record ContextChunk(
        String text,
        String documentName,
        int chunkIndex,
        double similarityScore
    ) {}
}

