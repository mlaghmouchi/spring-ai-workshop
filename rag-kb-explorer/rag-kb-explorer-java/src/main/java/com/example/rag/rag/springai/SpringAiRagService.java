package com.example.rag.rag.springai;

import com.example.rag.domain.Chunk;
import com.example.rag.domain.DocumentMetadata;
import com.example.rag.domain.QueryResult;
import com.example.rag.ingestion.EmbeddingService;
import com.example.rag.rag.RagService;
import com.example.rag.vectorstore.DocumentRepository;
import com.example.rag.vectorstore.DocumentRepositoryImpl;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("springAiRagService")
public class SpringAiRagService implements RagService {
    
    private final ChatClient chatClient;
    private final EmbeddingService embeddingService;
    private final DocumentRepositoryImpl documentRepositoryImpl;
    private final DocumentRepository documentRepository;
    private final SpringAiPromptBuilder promptBuilder;
    
    @Value("${rag.retrieval.top-k:5}")
    private int defaultTopK;
    
    public SpringAiRagService(
            ChatClient chatClient,
            EmbeddingService embeddingService,
            DocumentRepositoryImpl documentRepositoryImpl,
            DocumentRepository documentRepository,
            SpringAiPromptBuilder promptBuilder) {
        this.chatClient = chatClient;
        this.embeddingService = embeddingService;
        this.documentRepositoryImpl = documentRepositoryImpl;
        this.documentRepository = documentRepository;
        this.promptBuilder = promptBuilder;
    }
    
    @Override
    public QueryResult ask(String question) {
        return ask(question, defaultTopK);
    }
    
    @Override
    public QueryResult ask(String question, int topK) {
        long startTime = System.currentTimeMillis();
        
        List<Float> queryEmbedding = embeddingService.embedText(question);
        
        List<Chunk> retrievedChunks = documentRepositoryImpl.findSimilarChunks(queryEmbedding, topK);
        
        List<SpringAiPromptBuilder.ContextChunk> contextChunks = retrievedChunks.stream()
            .map(chunk -> {
                String docName = documentRepository.findById(chunk.getDocumentId())
                    .map(DocumentMetadata::getFileName)
                    .orElse("Document " + chunk.getDocumentId());
                return new SpringAiPromptBuilder.ContextChunk(
                    chunk.getText(),
                    docName,
                    chunk.getChunkIndex(),
                    chunk.getSimilarityScore() != null ? chunk.getSimilarityScore() : 0.0
                );
            })
            .collect(Collectors.toList());
        
        String prompt = promptBuilder.buildPromptWithMetadata(question, contextChunks);
        
        Prompt chatPrompt = new Prompt(prompt);
        ChatResponse response = chatClient.prompt(chatPrompt)
                .call()
                .chatResponse();
        assert response != null;
        String answer = response.getResult().getOutput().getText();
        
        double confidenceScore = retrievedChunks.stream()
            .filter(chunk -> chunk.getSimilarityScore() != null)
            .mapToDouble(Chunk::getSimilarityScore)
            .average()
            .orElse(0.0);
        
        long processingTime = System.currentTimeMillis() - startTime;
        
        List<QueryResult.RetrievedChunk> resultChunks = retrievedChunks.stream()
            .map(chunk -> {
                String docName = documentRepository.findById(chunk.getDocumentId())
                    .map(DocumentMetadata::getFileName)
                    .orElse("Document " + chunk.getDocumentId());
                return QueryResult.RetrievedChunk.builder()
                    .chunkId(chunk.getId().toString())
                    .text(chunk.getText())
                    .similarityScore(chunk.getSimilarityScore())
                    .documentId(chunk.getDocumentId().toString())
                    .documentName(docName)
                    .chunkIndex(chunk.getChunkIndex())
                    .startCharIndex(chunk.getStartCharIndex())
                    .endCharIndex(chunk.getEndCharIndex())
                    .build();
            })
            .collect(Collectors.toList());
        
        return QueryResult.builder()
            .answer(answer)
            .retrievedChunks(resultChunks)
            .confidenceScore(confidenceScore)
            .modelUsed("Azure OpenAI GPT-4 (Spring AI)")
            .processingTimeMs(processingTime)
            .build();
    }
    
    @Override
    public QueryResult ask(String question, int topK, UUID documentId) {
        long startTime = System.currentTimeMillis();
        
        List<Float> queryEmbedding = embeddingService.embedText(question);
        
        List<Chunk> retrievedChunks = documentRepositoryImpl.findSimilarChunks(queryEmbedding, topK, documentId);
        
        List<SpringAiPromptBuilder.ContextChunk> contextChunks = retrievedChunks.stream()
            .map(chunk -> {
                String docName = documentRepository.findById(chunk.getDocumentId())
                    .map(DocumentMetadata::getFileName)
                    .orElse("Document " + chunk.getDocumentId());
                return new SpringAiPromptBuilder.ContextChunk(
                    chunk.getText(),
                    docName,
                    chunk.getChunkIndex(),
                    chunk.getSimilarityScore() != null ? chunk.getSimilarityScore() : 0.0
                );
            })
            .collect(Collectors.toList());
        
        String prompt = promptBuilder.buildPromptWithMetadata(question, contextChunks);
        
        Prompt chatPrompt = new Prompt(prompt);
        ChatResponse response = chatClient.prompt(chatPrompt)
                .call()
                .chatResponse();
        assert response != null;
        String answer = response.getResult().getOutput().getText();
        
        double confidenceScore = retrievedChunks.stream()
            .filter(chunk -> chunk.getSimilarityScore() != null)
            .mapToDouble(Chunk::getSimilarityScore)
            .average()
            .orElse(0.0);
        
        long processingTime = System.currentTimeMillis() - startTime;
        
        List<QueryResult.RetrievedChunk> resultChunks = retrievedChunks.stream()
            .map(chunk -> {
                String docName = documentRepository.findById(chunk.getDocumentId())
                    .map(DocumentMetadata::getFileName)
                    .orElse("Document " + chunk.getDocumentId());
                return QueryResult.RetrievedChunk.builder()
                    .chunkId(chunk.getId().toString())
                    .text(chunk.getText())
                    .similarityScore(chunk.getSimilarityScore())
                    .documentId(chunk.getDocumentId().toString())
                    .documentName(docName)
                    .chunkIndex(chunk.getChunkIndex())
                    .startCharIndex(chunk.getStartCharIndex())
                    .endCharIndex(chunk.getEndCharIndex())
                    .build();
            })
            .collect(Collectors.toList());
        
        return QueryResult.builder()
            .answer(answer)
            .retrievedChunks(resultChunks)
            .confidenceScore(confidenceScore)
            .modelUsed("Azure OpenAI GPT-4 (Spring AI)")
            .processingTimeMs(processingTime)
            .build();
    }
}

