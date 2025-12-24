package com.example.rag.rag;

import com.example.rag.domain.QueryResult;

import java.util.UUID;

public interface RagService {
    
    QueryResult ask(String question);
    
    QueryResult ask(String question, int topK);
    
    QueryResult ask(String question, int topK, UUID documentId);
}

