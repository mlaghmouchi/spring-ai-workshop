package com.example.rag.ingestion;

import com.example.rag.utils.MarkdownUtils;
import com.example.rag.utils.PdfUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class TextExtractionService {
    
    private final PdfUtils pdfUtils;
    private final MarkdownUtils markdownUtils;
    
    public TextExtractionService(PdfUtils pdfUtils, MarkdownUtils markdownUtils) {
        this.pdfUtils = pdfUtils;
        this.markdownUtils = markdownUtils;
    }
    
    public String extractText(MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        String fileName = file.getOriginalFilename();
        
        if (contentType == null && fileName != null) {
            contentType = inferContentType(fileName);
        }
        
        return switch (contentType) {
            case "application/pdf" -> pdfUtils.extractText(file.getInputStream());
            case "text/markdown", "text/x-markdown" -> markdownUtils.extractText(file.getInputStream());
            case "text/plain" -> new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
            default -> {
                if (fileName != null && fileName.endsWith(".md")) {
                    yield markdownUtils.extractText(file.getInputStream());
                } else if (fileName != null && fileName.endsWith(".txt")) {
                    yield new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
                } else {
                    throw new UnsupportedOperationException("Unsupported file type: " + contentType);
                }
            }
        };
    }
    
    private String inferContentType(String fileName) {
        if (fileName.endsWith(".pdf")) {
            return "application/pdf";
        } else if (fileName.endsWith(".md") || fileName.endsWith(".markdown")) {
            return "text/markdown";
        } else if (fileName.endsWith(".txt")) {
            return "text/plain";
        }
        return "application/octet-stream";
    }
}

