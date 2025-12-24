package com.example.rag.vectorstore;

import com.example.rag.domain.Chunk;
import com.pgvector.PGvector;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component("pgVectorStoreAdapter")
@ConditionalOnBean(VectorStore.class)
public class PgVectorStoreAdapter {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    private final VectorStore vectorStore;
    
    public PgVectorStoreAdapter(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }
    
    @Transactional
    public void saveChunks(List<Chunk> chunks) {
        saveChunksDirectly(chunks);
    }
    
    private void saveChunksDirectly(List<Chunk> chunks) {
        Session session = entityManager.unwrap(Session.class);
        session.doWork(new Work() {
            @Override
            public void execute(Connection conn) {
                try {
                    String sql = """
                        INSERT INTO vector_store (id, document_id, chunk_index, content, embedding, metadata)
                        VALUES (?, ?, ?, ?, ?, ?::jsonb)
                        ON CONFLICT (id) DO UPDATE SET
                            content = EXCLUDED.content,
                            embedding = EXCLUDED.embedding,
                            metadata = EXCLUDED.metadata
                        """;
                    
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        for (Chunk chunk : chunks) {
                            stmt.setObject(1, chunk.getId());
                            stmt.setObject(2, chunk.getDocumentId());
                            stmt.setInt(3, chunk.getChunkIndex());
                            stmt.setString(4, chunk.getText());
                            
                            if (chunk.getEmbedding() != null) {
                                float[] embeddingArray = new float[chunk.getEmbedding().size()];
                                for (int i = 0; i < chunk.getEmbedding().size(); i++) {
                                    embeddingArray[i] = chunk.getEmbedding().get(i);
                                }
                                stmt.setObject(5, new PGvector(embeddingArray));
                            } else {
                                stmt.setObject(5, null);
                            }
                            
                            stmt.setString(6, chunk.getMetadata());
                            
                            stmt.addBatch();
                        }
                        stmt.executeBatch();
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Failed to save chunks to pgvector", e);
                }
            }
        });
    }
    
    public List<Chunk> findSimilarChunks(List<Float> queryEmbedding, int topK) {
        return findSimilarChunks(queryEmbedding, topK, null);
    }
    
    public List<Chunk> findSimilarChunks(List<Float> queryEmbedding, int topK, UUID documentId) {
        Session session = entityManager.unwrap(Session.class);
        final List<Chunk> result = new ArrayList<>();
        
        session.doWork(new Work() {
            @Override
            public void execute(Connection conn) {
                try {
                    float[] embeddingArray = new float[queryEmbedding.size()];
                    for (int i = 0; i < queryEmbedding.size(); i++) {
                        embeddingArray[i] = queryEmbedding.get(i);
                    }
                    PGvector queryVector = new PGvector(embeddingArray);
                    
                    String sql = documentId != null
                        ? """
                            SELECT id, document_id, chunk_index, content, embedding, metadata,
                                   (embedding <=> ?::vector) as distance
                            FROM vector_store
                            WHERE document_id = ?
                            ORDER BY embedding <=> ?::vector
                            LIMIT ?
                            """
                        : """
                            SELECT id, document_id, chunk_index, content, embedding, metadata,
                                   (embedding <=> ?::vector) as distance
                            FROM vector_store
                            ORDER BY embedding <=> ?::vector
                            LIMIT ?
                            """;
                    
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        int paramIndex = 1;
                        stmt.setObject(paramIndex++, queryVector);
                        
                        if (documentId != null) {
                            stmt.setObject(paramIndex++, documentId);
                            stmt.setObject(paramIndex++, queryVector);
                        } else {
                            stmt.setObject(paramIndex++, queryVector);
                        }
                        
                        stmt.setInt(paramIndex, topK);
                        
                        try (ResultSet rs = stmt.executeQuery()) {
                            while (rs.next()) {
                                String metadataStr = rs.getString("metadata");
                                
                                Chunk chunk = Chunk.builder()
                                    .id((UUID) rs.getObject("id"))
                                    .documentId((UUID) rs.getObject("document_id"))
                                    .chunkIndex(rs.getInt("chunk_index"))
                                    .text(rs.getString("content"))
                                    .metadata(metadataStr)
                                    .similarityScore(1.0 - rs.getDouble("distance")) // Convert distance to similarity
                                    .build();
                                result.add(chunk);
                            }
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Failed to find similar chunks", e);
                }
            }
        });
        
        return result;
    }
    
    private java.util.Map<String, Object> createMetadata(Chunk chunk) {
        java.util.Map<String, Object> metadata = new java.util.HashMap<>();
        metadata.put("chunkId", chunk.getId().toString());
        metadata.put("documentId", chunk.getDocumentId().toString());
        metadata.put("chunkIndex", chunk.getChunkIndex());
        metadata.put("startCharIndex", chunk.getStartCharIndex());
        metadata.put("endCharIndex", chunk.getEndCharIndex());
        if (chunk.getMetadata() != null) {
            metadata.put("additionalMetadata", chunk.getMetadata());
        }
        return metadata;
    }
}

