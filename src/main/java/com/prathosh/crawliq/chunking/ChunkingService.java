package com.prathosh.crawliq.chunking;

import com.prathosh.crawliq.crawler.CrawledPage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ChunkingService {

    private static final int CHUNK_SIZE = 500;
    private static final int OVERLAP = 100;

    public List<DocumentChunk> chunkText(String text, String sourceUrl) {
        List<DocumentChunk> chunks = new ArrayList<>();
        
        if (text == null || text.isBlank()) {
            return chunks;
        }

        int step = CHUNK_SIZE - OVERLAP;
        
        for (int i = 0; i < text.length(); i += step) {
            int end = Math.min(i + CHUNK_SIZE, text.length());
            String chunkContent = text.substring(i, end).trim();
            
            if (!chunkContent.isEmpty()) {
                DocumentChunk chunk = DocumentChunk.builder()
                        .chunkId(UUID.randomUUID().toString())
                        .sourceUrl(sourceUrl)
                        .content(chunkContent)
                        .build();
                chunks.add(chunk);
            }
            
            // If the remaining text is less than chunk size, we're done
            if (end == text.length()) {
                break;
            }
        }
        
        return chunks;
    }

    public List<DocumentChunk> chunkPages(List<CrawledPage> pages) {
        List<DocumentChunk> allChunks = new ArrayList<>();
        
        for (CrawledPage page : pages) {
            List<DocumentChunk> pageChunks = chunkText(page.getText(), page.getUrl());
            allChunks.addAll(pageChunks);
        }
        
        return allChunks;
    }
}
