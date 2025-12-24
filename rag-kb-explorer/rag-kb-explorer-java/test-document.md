# RAG Test Document

## What is RAG?

Retrieval-Augmented Generation (RAG) combines large language models with external knowledge bases. The process has four steps:

1. Document ingestion and chunking
2. Query processing and embedding
3. Similarity search and retrieval
4. Answer generation using context

## Key Components

### Vector Store
Stores document embeddings for similarity search. Common options include pgvector and Qdrant.

### Embeddings
Numerical representations of text that capture semantic meaning.

### Chunking
Documents are split into smaller chunks. Key parameters:
- Chunk size: 500-2000 characters
- Chunk overlap: Preserves context between chunks

## Spring AI Framework

Spring AI provides abstractions for AI models:
- Chat model integration
- Embedding generation
- Vector store abstraction
- Prompt templates

## LangChain4j Framework

Java implementation of LangChain with:
- Multiple LLM provider support
- Vector database integration
- Document loaders
- Composable workflows

## Query Process

1. Convert question to embedding
2. Find similar document chunks
3. Retrieve top K chunks
4. Generate answer with context

## Best Practices

- Chunk size: 1000-1500 characters is balanced
- Top-K: 5-10 chunks work well
- Filter by document when needed

## Test Questions

Try asking:
- What is RAG?
- How does chunking work?
- What are the key components?
