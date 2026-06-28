package com.prathosh.crawliq.retrieval;

import com.prathosh.crawliq.embedding.EmbeddingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    @PostMapping
    public ResponseEntity<SearchResponse> search(@Valid @RequestBody SearchRequest request) {
        float[] queryVector = embeddingService.embedQuery(request.getQuestion());
        List<SearchMatch> matches = vectorStoreService.search(queryVector, 5);
        return ResponseEntity.ok(SearchResponse.builder().matches(matches).build());
    }
}
