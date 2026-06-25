package com.prathosh.crawliq.embedding;

import com.prathosh.crawliq.chunking.ChunkingService;
import com.prathosh.crawliq.chunking.DocumentChunk;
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
@RequestMapping("/api/embed")
@RequiredArgsConstructor
public class EmbeddingController {

    private final WebCrawlerService webCrawlerService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;

    @PostMapping
    public ResponseEntity<EmbeddingResponse> createEmbeddings(@Valid @RequestBody EmbeddingRequest request) {
        // 1. Crawl
        RecursiveCrawlResult crawlResult = webCrawlerService.crawl(request.getUrl());
        
        // 2. Chunk
        List<DocumentChunk> chunks = chunkingService.chunkPages(crawlResult.getCrawledPages());
        
        // 3. Embed
        List<EmbeddingResult> embeddings = embeddingService.embedChunks(chunks);
        
        // 4. Respond
        int dimension = embeddings.isEmpty() ? 0 : embeddings.get(0).getVectorDimension();
        EmbeddingResponse response = EmbeddingResponse.builder()
                .pagesCrawled(crawlResult.getPagesCrawled())
                .chunksCreated(chunks.size())
                .embeddingsCreated(embeddings.size())
                .vectorDimension(dimension)
                .build();
                
        return ResponseEntity.ok(response);
    }
}
