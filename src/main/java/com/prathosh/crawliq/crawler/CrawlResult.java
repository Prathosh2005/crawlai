package com.prathosh.crawliq.crawler;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CrawlResult {
    private String title;
    private int textLength;
    private int linksFound;
}
