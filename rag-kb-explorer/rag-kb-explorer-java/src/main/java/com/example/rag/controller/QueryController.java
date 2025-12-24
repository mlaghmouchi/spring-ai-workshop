package com.example.rag.controller;

import com.example.rag.comparison.AnswerComparisonService;
import com.example.rag.domain.ComparisonResult;
import com.example.rag.domain.QueryResult;
import com.example.rag.rag.RagService;
import com.example.rag.tracing.LangSmithTracer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/ask")
public class QueryController {
    
    private final RagService springAiRagService;
    private final RagService langChainRagService;
    private final AnswerComparisonService comparisonService;
    private final LangSmithTracer tracer;
    
    public QueryController(
            @Qualifier("springAiRagService") RagService springAiRagService,
            @Qualifier("langChainRagService") RagService langChainRagService,
            AnswerComparisonService comparisonService,
            LangSmithTracer tracer) {
        this.springAiRagService = springAiRagService;
        this.langChainRagService = langChainRagService;
        this.comparisonService = comparisonService;
        this.tracer = tracer;
    }
    
    @PostMapping
    public ResponseEntity<QueryResult> ask(
            @RequestParam("question") String question,
            @RequestParam(value = "topK", defaultValue = "5") int topK,
            @RequestParam(value = "framework", defaultValue = "spring") String framework,
            @RequestParam(value = "documentId", required = false) String documentId) {
        
        RagService service = "langchain".equalsIgnoreCase(framework) 
            ? langChainRagService 
            : springAiRagService;
        
        QueryResult result;
        if (documentId != null && !documentId.isEmpty()) {
            UUID docId = UUID.fromString(documentId);
            result = service.ask(question, topK, docId);
        } else {
            result = service.ask(question, topK);
        }
        
        tracer.traceRagQuery(question, result.getAnswer(), result.getProcessingTimeMs(), framework);
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/spring")
    public ResponseEntity<QueryResult> askSpring(
            @RequestParam("question") String question,
            @RequestParam(value = "topK", defaultValue = "5") int topK,
            @RequestParam(value = "documentId", required = false) String documentId) {
        
        QueryResult result;
        if (documentId != null && !documentId.isEmpty()) {
            UUID docId = UUID.fromString(documentId);
            result = springAiRagService.ask(question, topK, docId);
        } else {
            result = springAiRagService.ask(question, topK);
        }
        
        tracer.traceRagQuery(question, result.getAnswer(), result.getProcessingTimeMs(), "spring");
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/langchain")
    public ResponseEntity<QueryResult> askLangChain(
            @RequestParam("question") String question,
            @RequestParam(value = "topK", defaultValue = "5") int topK,
            @RequestParam(value = "documentId", required = false) String documentId) {
        
        QueryResult result;
        if (documentId != null && !documentId.isEmpty()) {
            UUID docId = UUID.fromString(documentId);
            result = langChainRagService.ask(question, topK, docId);
        } else {
            result = langChainRagService.ask(question, topK);
        }
        
        tracer.traceRagQuery(question, result.getAnswer(), result.getProcessingTimeMs(), "langchain");
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/compare")
    public ResponseEntity<ComparisonResult> compareAnswers(
            @RequestParam("question") String question,
            @RequestParam(value = "topK", defaultValue = "5") int topK,
            @RequestParam(value = "documentId", required = false) String documentId) {
        
        UUID docId = null;
        if (documentId != null && !documentId.isEmpty()) {
            docId = UUID.fromString(documentId);
        }
        
        ComparisonResult result = comparisonService.compareAnswers(question, topK, docId);
        
        if (result.getSpringAiAnswer() != null) {
            tracer.traceRagQuery(question, result.getSpringAiAnswer().getAnswer(), 
                result.getSpringAiAnswer().getProcessingTimeMs(), "spring");
        }
        if (result.getLangChain4jAnswer() != null) {
            tracer.traceRagQuery(question, result.getLangChain4jAnswer().getAnswer(), 
                result.getLangChain4jAnswer().getProcessingTimeMs(), "langchain");
        }
        
        return ResponseEntity.ok(result);
    }
}

