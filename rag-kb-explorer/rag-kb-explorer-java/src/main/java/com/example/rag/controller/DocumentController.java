package com.example.rag.controller;

import com.example.rag.domain.DocumentMetadata;
import com.example.rag.ingestion.IngestionPipeline;
import com.example.rag.tracing.LangSmithTracer;
import com.example.rag.vectorstore.DocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/documents")
public class DocumentController {
    
    private static final Logger logger = LoggerFactory.getLogger(DocumentController.class);
    
    private final IngestionPipeline ingestionPipeline;
    private final DocumentRepository documentRepository;
    private final LangSmithTracer tracer;
    
    public DocumentController(
            IngestionPipeline ingestionPipeline,
            DocumentRepository documentRepository,
            LangSmithTracer tracer) {
        this.ingestionPipeline = ingestionPipeline;
        this.documentRepository = documentRepository;
        this.tracer = tracer;
    }
    
    @PostMapping
    public ResponseEntity<DocumentMetadata> uploadDocument(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            long startTime = System.currentTimeMillis();
            DocumentMetadata metadata = ingestionPipeline.ingestDocument(file);
            long processingTime = System.currentTimeMillis() - startTime;
            
            tracer.traceChunking(metadata.getId().toString(), metadata.getChunkCount(), processingTime);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(metadata);
        } catch (IOException e) {
            logger.error("Error processing file: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid file: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.error("Unexpected error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<DocumentMetadata>> getAllDocuments() {
        List<DocumentMetadata> documents = documentRepository.findAllByOrderByUploadedAtDesc();
        return ResponseEntity.ok(documents);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DocumentMetadata> getDocument(@PathVariable UUID id) {
        return documentRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID id) {
        if (documentRepository.existsById(id)) {
            documentRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

