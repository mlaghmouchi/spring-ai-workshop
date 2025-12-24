package com.example.rag.vectorstore;

import com.example.rag.domain.Chunk;
import com.example.rag.ingestion.EmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public class DocumentRepositoryImpl {
    
    @Autowired(required = false)
    @Qualifier("pgVectorStoreAdapter")
    private PgVectorStoreAdapter pgVectorStoreAdapter;
    
    @Autowired(required = false)
    @Qualifier("qdrantStoreAdapter")
    private QdrantStoreAdapter qdrantStoreAdapter;
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Transactional
    public void saveChunks(List<Chunk> chunks) {
        if (pgVectorStoreAdapter != null) {
            pgVectorStoreAdapter.saveChunks(chunks);
        } else if (qdrantStoreAdapter != null) {
            qdrantStoreAdapter.saveChunks(chunks);
        } else {
            throw new IllegalStateException("No vector store adapter configured");
        }
    }
    
    public List<Chunk> findSimilarChunks(List<Float> queryEmbedding, int topK) {
        return findSimilarChunks(queryEmbedding, topK, null);
    }
    
    public List<Chunk> findSimilarChunks(List<Float> queryEmbedding, int topK, UUID documentId) {
        if (pgVectorStoreAdapter != null) {
            return pgVectorStoreAdapter.findSimilarChunks(queryEmbedding, topK, documentId);
        } else if (qdrantStoreAdapter != null) {
            return qdrantStoreAdapter.findSimilarChunks(queryEmbedding, topK, documentId);
        } else {
            throw new IllegalStateException("No vector store adapter configured");
        }
    }
    
    public List<Chunk> getChunksByDocumentId(UUID documentId) {
        return List.of();
    }
}

