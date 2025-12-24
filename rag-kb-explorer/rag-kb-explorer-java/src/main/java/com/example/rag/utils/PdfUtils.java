package com.example.rag.utils;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class PdfUtils {
    
    public String extractText(InputStream pdfInputStream) {
        try (PDDocument document = Loader.loadPDF(pdfInputStream.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract text from PDF", e);
        }
    }
    
    public int getPageCount(InputStream pdfInputStream) {
        try (PDDocument document = Loader.loadPDF(pdfInputStream.readAllBytes())) {
            return document.getNumberOfPages();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get page count from PDF", e);
        }
    }
}

