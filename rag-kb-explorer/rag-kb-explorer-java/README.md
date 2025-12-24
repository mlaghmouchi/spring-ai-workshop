# RAG Knowledge Base Explorer

A comprehensive RAG (Retrieval-Augmented Generation) system that demonstrates the differences between **Spring AI** and **LangChain4j** implementations. This project allows you to upload documents, process them, and query them using both frameworks side-by-side.

## 🎯 Features

- **Document Upload**: Support for PDFs, Markdown, and text files
- **Dual Framework Support**: Compare Spring AI vs LangChain4j implementations
- **Vector Storage**: Support for pgvector (PostgreSQL) and Qdrant
- **Azure OpenAI Integration**: Uses GPT-4 for chat and embeddings
- **LangSmith Tracing**: Observability and tracing support
- **Comparison Endpoint**: Side-by-side comparison of both frameworks
- **Confidence Scoring**: Measure how well answers are grounded in retrieved content

## 🏗️ Architecture

```
User Upload → Text Extraction → Chunking → Embedding → Vector Store
                                                              ↓
User Query → Embed Query → Retrieve Chunks → Build Prompt → GPT-4 → Answer
```

## 📋 Prerequisites

- Java 21+
- Maven 3.8+
- PostgreSQL 14+ with pgvector extension (or Qdrant)
- Azure OpenAI account with:
  - GPT-4 deployment
  - Text embedding model deployment

## 🚀 Setup

### Quick Start with Docker Compose

```bash
# Start PostgreSQL and Qdrant
docker-compose up -d

# Build and run
mvn clean package
mvn spring-boot:run
```

### Manual Setup

#### 1. Database Setup (PostgreSQL with pgvector)

```sql
-- Create database
CREATE DATABASE ragdb;

-- Enable pgvector extension
CREATE EXTENSION vector;

-- The application will create tables automatically via JPA
```

Or use Docker:
```bash
docker run -d --name postgres-rag \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=ragdb \
  -p 5432:5432 \
  pgvector/pgvector:pg16
```

#### 2. Configuration

Update `src/main/resources/application.yml`:

```yaml
azure:
  openai:
    endpoint: https://your-resource.openai.azure.com
    api-key: your-api-key
    deployment-name: gpt-4
    embedding-deployment-name: text-embedding-ada-002

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ragdb
    username: postgres
    password: postgres
```

Or set environment variables:
- `AZURE_OPENAI_ENDPOINT`
- `AZURE_OPENAI_API_KEY`
- `AZURE_OPENAI_DEPLOYMENT`
- `AZURE_OPENAI_EMBEDDING_DEPLOYMENT`

#### 3. Run the Application

```bash
mvn spring-boot:run
```

For detailed setup instructions, see [SETUP.md](SETUP.md)

## 📡 API Endpoints

### Health Checks

#### Health Check
```bash
GET /health
```

#### Readiness Check
```bash
GET /health/ready
```

### Document Management

#### Upload Document
```bash
POST /documents
Content-Type: multipart/form-data

file: <your-file.pdf>
```

#### List All Documents
```bash
GET /documents
```

#### Get Document
```bash
GET /documents/{id}
```

#### Delete Document
```bash
DELETE /documents/{id}
```

### Query Endpoints

#### Ask Question (Spring AI)
```bash
POST /ask/spring?question=What is the main topic?&topK=5
```

#### Ask Question (LangChain4j)
```bash
POST /ask/langchain?question=What is the main topic?&topK=5
```

#### Ask Question (Framework Selection)
```bash
POST /ask?question=What is the main topic?&topK=5&framework=spring
# or
POST /ask?question=What is the main topic?&topK=5&framework=langchain
```

#### Compare Both Frameworks
```bash
POST /ask/compare?question=What is the main topic?&topK=5
```

Returns:
```json
{
  "springAiAnswer": {
    "answer": "...",
    "confidenceScore": 0.85,
    "retrievedChunks": [...],
    "processingTimeMs": 1234
  },
  "langChain4jAnswer": {
    "answer": "...",
    "confidenceScore": 0.82,
    "retrievedChunks": [...],
    "processingTimeMs": 1456
  },
  "metrics": {
    "averageConfidenceSpring": 0.85,
    "averageConfidenceLangChain": 0.82,
    "chunksRetrievedSpring": 5,
    "chunksRetrievedLangChain": 5,
    "processingTimeSpring": 1234,
    "processingTimeLangChain": 1456
  }
}
```

## 🔍 Key Differences: Spring AI vs LangChain4j

### Spring AI Approach
- **Philosophy**: Spring Boot-native, auto-configuration
- **Abstractions**: `EmbeddingModel`, `VectorStore`, `ChatClient`
- **Configuration**: Bean-based, Spring-style
- **Best For**: Enterprise Spring Boot applications

### LangChain4j Approach
- **Philosophy**: Chain-based, explicit pipeline control
- **Abstractions**: `DocumentLoader`, `TextSplitter`, `EmbeddingStore`, `ChatLanguageModel`
- **Configuration**: More explicit, chain-oriented
- **Best For**: Complex AI workflows, agents, multi-step pipelines

## 🧪 Testing

```bash
# Run tests
mvn test

# Upload a test document
curl -X POST http://localhost:8080/documents \
  -F "file=@test-document.pdf"

# Ask a question
curl -X POST "http://localhost:8080/ask/compare?question=What%20is%20this%20document%20about?&topK=5"
```

## 📊 LangSmith Integration

To enable LangSmith tracing:

1. Set `langsmith.enabled=true` in `application.yml`
2. Set `LANGSMITH_API_KEY` environment variable
3. Traces will be logged (can be extended to send to LangSmith API)

## 🛠️ Configuration Options

### Chunking
```yaml
rag:
  chunking:
    chunk-size: 1000      # Characters per chunk
    chunk-overlap: 200    # Overlap between chunks
    strategy: fixed       # fixed, sentence, paragraph
```

### Retrieval
```yaml
rag:
  retrieval:
    top-k: 5             # Number of chunks to retrieve
```

### Vector Store
```yaml
rag:
  vectorstore:
    type: pgvector       # pgvector or qdrant
```

## 📚 Project Structure

```
src/main/java/com/example/rag/
├── config/              # Configuration classes
├── controller/          # REST controllers
├── domain/              # Domain models
├── ingestion/           # Document processing pipeline
├── rag/                 # RAG implementations
│   ├── springai/       # Spring AI implementation
│   └── langchain/      # LangChain4j implementation
├── vectorstore/         # Vector store adapters
├── comparison/          # Comparison service
├── tracing/             # LangSmith tracing
└── utils/               # Utility classes
```

## 🎓 Learning Outcomes

After working with this project, you'll understand:

1. **How Spring AI works**: Auto-configuration, Spring abstractions, easy integration
2. **How LangChain4j works**: Chain-based pipelines, explicit control, workflow building
3. **RAG Pipeline**: Document ingestion, chunking, embedding, retrieval, generation
4. **Vector Stores**: How to work with pgvector and Qdrant
5. **Observability**: Tracing and monitoring AI applications

## 🔧 Troubleshooting

### Common Issues

1. **pgvector extension not found**
   - Install pgvector: `CREATE EXTENSION vector;`
   - Or use the pgvector Docker image

2. **Azure OpenAI connection errors**
   - Verify endpoint and API key
   - Check deployment names match your Azure setup
   - Ensure endpoint format: `https://YOUR-RESOURCE.openai.azure.com` (no trailing slash)

3. **Out of memory**
   - Reduce chunk size
   - Process documents in batches

4. **No vector store adapter configured**
   - Check `rag.vectorstore.type` in `application.yml`
   - Ensure PostgreSQL is running (for pgvector)
   - Ensure Qdrant is running (for qdrant)

5. **File upload errors**
   - Check file size limits in `application.yml`
   - Verify file format is supported (PDF, Markdown, Text)

For more troubleshooting, see [SETUP.md](SETUP.md)

## 📝 License

This project is for educational purposes.

## 🤝 Contributing

This is a learning project. Feel free to experiment and extend it!

