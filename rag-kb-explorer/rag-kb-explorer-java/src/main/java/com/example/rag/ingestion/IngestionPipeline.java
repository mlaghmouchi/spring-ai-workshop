package com.example.rag.ingestion;

import com.example.rag.domain.Chunk;
import com.example.rag.domain.DocumentMetadata;
import com.example.rag.vectorstore.DocumentRepository;
import com.example.rag.vectorstore.DocumentRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class IngestionPipeline {
    
    private final TextExtractionService textExtractionService;
    private final DocumentStorageService documentStorageService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final DocumentRepository documentRepository;
    private final DocumentRepositoryImpl documentRepositoryImpl;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public IngestionPipeline(
            TextExtractionService textExtractionService,
            DocumentStorageService documentStorageService,
            ChunkingService chunkingService,
            EmbeddingService embeddingService,
            DocumentRepository documentRepository,
            DocumentRepositoryImpl documentRepositoryImpl) {
        this.textExtractionService = textExtractionService;
        this.documentStorageService = documentStorageService;
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.documentRepository = documentRepository;
        this.documentRepositoryImpl = documentRepositoryImpl;
    }
    
    @Transactional
    public DocumentMetadata ingestDocument(MultipartFile file) throws IOException {
        String extractedText = textExtractionService.extractText(file);
        
        DocumentMetadata metadata = documentStorageService.createMetadata(file, extractedText);
        metadata = documentRepository.save(metadata);
        
        entityManager.flush();
        
        List<Chunk> chunks = chunkingService.chunkText(extractedText, metadata.getId());
        
        chunks = embeddingService.embedChunks(chunks);
        
        documentRepositoryImpl.saveChunks(chunks);
        
        documentStorageService.updateProcessingStatus(metadata, "COMPLETED", chunks.size());
        metadata = documentRepository.save(metadata);
        
        return metadata;
    }
}

