package com.prathosh.crawliq.chunking;

import com.prathosh.crawliq.crawler.RecursiveCrawlResult;
import com.prathosh.crawliq.crawler.WebCrawlerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chunks")
@RequiredArgsConstructor
public class ChunkingController {

    private final WebCrawlerService webCrawlerService;
    private final ChunkingService chunkingService;

    @PostMapping
    public ResponseEntity<ChunkResponse> createChunks(@Valid @RequestBody ChunkRequest request) {
        // 1. Crawl website
        RecursiveCrawlResult crawlResult = webCrawlerService.crawl(request.getUrl());
        
        // 2. Chunk all pages
        List<DocumentChunk> allChunks = chunkingService.chunkPages(crawlResult.getCrawledPages());
        
        // 3. Return response
        ChunkResponse response = ChunkResponse.builder()
                .pagesCrawled(crawlResult.getPagesCrawled())
                .chunksCreated(allChunks.size())
                .build();
                
        return ResponseEntity.ok(response);
    }
}
