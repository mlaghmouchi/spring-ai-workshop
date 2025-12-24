package com.example.rag.vectorstore;

import com.example.rag.domain.Chunk;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component("qdrantStoreAdapter")
@ConditionalOnProperty(name = "rag.vectorstore.type", havingValue = "qdrant")
public class QdrantStoreAdapter {
    
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    
    public QdrantStoreAdapter(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
    }
    
    public void saveChunks(List<Chunk> chunks) {
        List<TextSegment> segments = new ArrayList<>();
        List<Embedding> embeddings = new ArrayList<>();
        
        for (Chunk chunk : chunks) {
            Metadata metadata = createMetadata(chunk);
            TextSegment segment = TextSegment.from(chunk.getText(), metadata);
            segments.add(segment);
            
            if (chunk.getEmbedding() != null) {
                float[] embeddingArray = new float[chunk.getEmbedding().size()];
                for (int i = 0; i < chunk.getEmbedding().size(); i++) {
                    embeddingArray[i] = chunk.getEmbedding().get(i);
                }
                embeddings.add(new Embedding(embeddingArray));
            }
        }
        
        if (embeddings.size() < segments.size()) {
            List<Embedding> generatedEmbeddings = embeddingModel.embedAll(segments).content();
            embeddings = generatedEmbeddings;
        }
        
        embeddingStore.addAll(embeddings, segments);
    }
    
    public List<Chunk> findSimilarChunks(List<Float> queryEmbedding, int topK) {
        return findSimilarChunks(queryEmbedding, topK, null);
    }
    
    public List<Chunk> findSimilarChunks(List<Float> queryEmbedding, int topK, UUID documentId) {
        float[] embeddingArray = new float[queryEmbedding.size()];
        for (int i = 0; i < queryEmbedding.size(); i++) {
            embeddingArray[i] = queryEmbedding.get(i);
        }
        
        Embedding queryEmbeddingObj = new Embedding(embeddingArray);
        
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
            .queryEmbedding(queryEmbeddingObj)
            .maxResults(topK)
            .minScore(0.0)
            .build();
        
        List<dev.langchain4j.store.embedding.EmbeddingMatch<TextSegment>> matches = 
            embeddingStore.search(searchRequest).matches();
        
        List<Chunk> chunks = new ArrayList<>();
        for (dev.langchain4j.store.embedding.EmbeddingMatch<TextSegment> match : matches) {
            TextSegment segment = match.embedded();
            
            Metadata metadata = segment.metadata();

            if (documentId != null) {
                String docId = metadata.getString("documentId");
                if (docId == null || !documentId.toString().equals(docId)) {
                    continue;
                }
            }

            Chunk chunk = Chunk.builder()
                    .id(UUID.fromString(metadata.getString("chunkId")))
                    .documentId(UUID.fromString(metadata.getString("documentId")))
                    .chunkIndex(Integer.parseInt(metadata.getString("chunkIndex")))
                    .text(segment.text())
                    .similarityScore((double) match.score())
                    .metadata(metadata.getString("additionalMetadata"))
                    .build();
            
            chunks.add(chunk);
        }
        
        return chunks;
    }
    
    private Metadata createMetadata(Chunk chunk) {
        Metadata metadata = new Metadata();
        metadata.put("chunkId", chunk.getId().toString());
        metadata.put("documentId", chunk.getDocumentId().toString());
        metadata.put("chunkIndex", String.valueOf(chunk.getChunkIndex()));
        metadata.put("startCharIndex", String.valueOf(chunk.getStartCharIndex()));
        metadata.put("endCharIndex", String.valueOf(chunk.getEndCharIndex()));
        if (chunk.getMetadata() != null) {
            metadata.put("additionalMetadata", chunk.getMetadata());
        }
        return metadata;
    }
}

