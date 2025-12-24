package com.example.rag.utils;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.profile.pegdown.Extensions;
import com.vladsch.flexmark.profile.pegdown.PegdownOptionsAdapter;
import com.vladsch.flexmark.util.data.DataHolder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class MarkdownUtils {
    
    private final Parser parser;
    private final HtmlRenderer renderer;
    
    public MarkdownUtils() {
        DataHolder options = PegdownOptionsAdapter.flexmarkOptions(
            Extensions.ALL & ~Extensions.ANCHORLINKS
        );
        this.parser = Parser.builder(options).build();
        this.renderer = HtmlRenderer.builder(options).build();
    }
    
    public String extractText(InputStream markdownInputStream) {
        try {
            String markdown = new String(markdownInputStream.readAllBytes(), StandardCharsets.UTF_8);
            return markdown;
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract text from Markdown", e);
        }
    }
    
    public String markdownToHtml(String markdown) {
        var document = parser.parse(markdown);
        return renderer.render(document);
    }
}

