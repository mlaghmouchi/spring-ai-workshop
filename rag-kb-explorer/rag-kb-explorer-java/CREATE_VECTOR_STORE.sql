-- Script to create vector_store table manually
-- Run this in psql if the table doesn't exist

-- Step 1: Make sure you're in the correct database
\c ragdb

-- Step 2: Create pgvector extension (if not exists)
CREATE EXTENSION IF NOT EXISTS vector;

-- Step 3: Check if documents table exists (needed for foreign key)
SELECT EXISTS (
    SELECT FROM information_schema.tables 
    WHERE table_schema = 'public' 
    AND table_name = 'documents'
);

-- Step 4: Create vector_store table
-- Option A: With foreign key constraint (if documents table exists)
CREATE TABLE IF NOT EXISTS vector_store (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL,
    chunk_index INTEGER NOT NULL,
    content TEXT NOT NULL,
    embedding vector(1536),
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE
);

-- Option B: Without foreign key constraint (if documents table doesn't exist yet)
-- Uncomment this if Option A fails:
/*
CREATE TABLE IF NOT EXISTS vector_store (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL,
    chunk_index INTEGER NOT NULL,
    content TEXT NOT NULL,
    embedding vector(1536),
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
*/

-- Step 5: Create indexes for performance
CREATE INDEX IF NOT EXISTS vector_store_embedding_idx ON vector_store 
USING hnsw (embedding vector_cosine_ops);

CREATE INDEX IF NOT EXISTS vector_store_document_id_idx ON vector_store(document_id);

-- Step 6: Verify table was created
\d vector_store

-- Step 7: Check if it's empty
SELECT COUNT(*) FROM vector_store;

