package com.prathosh.crawliq.crawler;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RecursiveCrawlResult {
    private int pagesCrawled;
    private int totalLinksDiscovered;
    private int totalTextLength;
    private List<CrawledPage> crawledPages;
}
