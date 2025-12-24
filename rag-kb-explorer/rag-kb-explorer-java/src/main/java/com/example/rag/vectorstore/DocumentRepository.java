package com.example.rag.vectorstore;

import com.example.rag.domain.Chunk;
import com.example.rag.domain.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentMetadata, UUID> {
    
    List<DocumentMetadata> findAllByOrderByUploadedAtDesc();
}

