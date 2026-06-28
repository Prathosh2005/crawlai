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
import lombok.extern.slf4j.Slf4j;

import com.prathosh.crawliq.retrieval.StoredEmbedding;
import com.prathosh.crawliq.retrieval.VectorStoreService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/embed")
@RequiredArgsConstructor
@Slf4j
public class EmbeddingController {

    private final WebCrawlerService webCrawlerService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    @PostMapping
    public ResponseEntity<EmbeddingResponse> createEmbeddings(@Valid @RequestBody EmbeddingRequest request) {
        // 1. Crawl
        RecursiveCrawlResult crawlResult = webCrawlerService.crawl(request.getUrl());
        
        // 2. Chunk
        List<DocumentChunk> chunks = chunkingService.chunkPages(crawlResult.getCrawledPages());
        
        // 3. Embed
        List<EmbeddingResult> embeddings = embeddingService.embedChunks(chunks);
        
        // 4. Store
        Map<String, DocumentChunk> chunkMap = chunks.stream()
                .collect(Collectors.toMap(DocumentChunk::getChunkId, c -> c));
        
        List<StoredEmbedding> storedEmbeddings = new ArrayList<>();
        for (EmbeddingResult er : embeddings) {
            DocumentChunk c = chunkMap.get(er.getChunkId());
            if (c != null && er.getVector() != null) {
                log.info("Preparing to store chunkId: {}, vector dimension: {}", er.getChunkId(), er.getVector().length);
                storedEmbeddings.add(StoredEmbedding.builder()
                        .chunkId(er.getChunkId())
                        .sourceUrl(er.getSourceUrl())
                        .content(c.getContent())
                        .embedding(er.getVector())
                        .build());
            }
        }
        vectorStoreService.store(storedEmbeddings);

        // 5. Respond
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
