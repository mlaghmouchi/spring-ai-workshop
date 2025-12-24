package com.example.rag.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "rag.vectorstore.type", havingValue = "pgvector", matchIfMissing = false)
public class DatabaseInitializer {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @PostConstruct
    public void initializeDatabase() {
        try {
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS vector");
            System.out.println("✓ pgvector extension created/verified");
        } catch (Exception e) {
            System.err.println("Warning: Could not create pgvector extension: " + e.getMessage());
        }
        
        try {
            jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS vector_store (
                    id UUID PRIMARY KEY,
                    document_id UUID NOT NULL,
                    chunk_index INTEGER NOT NULL,
                    content TEXT NOT NULL,
                    embedding vector(1536),
                    metadata JSONB,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE
                )
                """);
            System.out.println("✓ vector_store table created/verified");
        } catch (Exception e) {
            System.err.println("Warning: Could not create vector_store table: " + e.getMessage());
            try {
                jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS vector_store (
                        id UUID PRIMARY KEY,
                        document_id UUID NOT NULL,
                        chunk_index INTEGER NOT NULL,
                        content TEXT NOT NULL,
                        embedding vector(1536),
                        metadata JSONB,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
                System.out.println("✓ vector_store table created (without foreign key constraint)");
            } catch (Exception e2) {
                System.err.println("Error: Could not create vector_store table: " + e2.getMessage());
            }
        }
        
        try {
            jdbcTemplate.execute("""
                CREATE INDEX IF NOT EXISTS vector_store_embedding_idx ON vector_store 
                USING hnsw (embedding vector_cosine_ops)
                """);
            jdbcTemplate.execute("""
                CREATE INDEX IF NOT EXISTS vector_store_document_id_idx ON vector_store(document_id)
                """);
            System.out.println("✓ vector_store indexes created/verified");
        } catch (Exception e) {
            System.err.println("Warning: Could not create indexes: " + e.getMessage());
        }
    }
}

