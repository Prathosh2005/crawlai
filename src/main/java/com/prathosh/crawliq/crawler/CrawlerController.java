package com.prathosh.crawliq.crawler;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crawl")
@RequiredArgsConstructor
public class CrawlerController {

    private final WebCrawlerService webCrawlerService;

    @PostMapping
    public ResponseEntity<RecursiveCrawlResult> crawl(@Valid @RequestBody CrawlRequest request) {
        RecursiveCrawlResult result = webCrawlerService.crawl(request.getUrl());
        return ResponseEntity.ok(result);
    }
}
