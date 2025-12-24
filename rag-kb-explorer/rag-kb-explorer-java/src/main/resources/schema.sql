-- Vector Store Table for pgvector
-- This table stores document chunks with their embeddings

-- IMPORTANT: The pgvector extension must be installed and enabled BEFORE running this script
-- Run this command first: CREATE EXTENSION IF NOT EXISTS vector;
-- See INSTALL_PGVECTOR_WINDOWS.md for installation instructions

CREATE TABLE IF NOT EXISTS vector_store (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL,
    chunk_index INTEGER NOT NULL,
    content TEXT NOT NULL,
    embedding vector(1536), -- Adjust dimension based on your embedding model
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE
);

-- Create index for vector similarity search
CREATE INDEX IF NOT EXISTS vector_store_embedding_idx ON vector_store 
USING hnsw (embedding vector_cosine_ops);

-- Create index for document lookup
CREATE INDEX IF NOT EXISTS vector_store_document_id_idx ON vector_store(document_id);
