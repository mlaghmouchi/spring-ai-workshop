package com.example.rag.ingestion;

import com.example.rag.domain.DocumentMetadata;
import com.example.rag.domain.DocumentMetadata.DocumentMetadataBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DocumentStorageService {
    
    public DocumentMetadata createMetadata(MultipartFile file, String extractedText) {
        DocumentMetadataBuilder builder = DocumentMetadata.builder()
            .fileName(file.getOriginalFilename())
            .contentType(file.getContentType())
            .fileSize(file.getSize())
            .originalText(extractedText)
            .uploadedAt(LocalDateTime.now())
            .processingStatus("PENDING")
            .chunkCount(0);
        
        return builder.build();
    }
    
    public void updateProcessingStatus(DocumentMetadata metadata, String status, int chunkCount) {
        metadata.setProcessingStatus(status);
        metadata.setChunkCount(chunkCount);
        metadata.setProcessedAt(LocalDateTime.now());
    }
}

