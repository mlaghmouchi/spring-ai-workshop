package com.example.rag.rag.langchain;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LangChainPromptBuilder {
    
    private static final String SYSTEM_PROMPT = """
        You are a helpful assistant that answers questions based on the provided context.
        Use only the information from the context to answer the question.
        If the context doesn't contain enough information to answer the question, say so.
        Be concise and accurate in your responses.
        """;
    
    public List<dev.langchain4j.data.message.ChatMessage> buildMessages(
            String question, 
            List<ContextChunk> contextChunks) {
        
        StringBuilder contextBuilder = new StringBuilder();
        contextBuilder.append("Context:\n");
        
        for (int i = 0; i < contextChunks.size(); i++) {
            ContextChunk chunk = contextChunks.get(i);
            contextBuilder.append(String.format("[%d] (Document: %s, Chunk %d)\n%s\n\n", 
                i + 1, 
                chunk.documentName(), 
                chunk.chunkIndex(),
                chunk.text()));
        }
        
        contextBuilder.append("\nQuestion: ").append(question);
        
        return List.of(
            new SystemMessage(SYSTEM_PROMPT),
            new UserMessage(contextBuilder.toString())
        );
    }
    
    public record ContextChunk(
        String text,
        String documentName,
        int chunkIndex,
        double similarityScore
    ) {}
}

