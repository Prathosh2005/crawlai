package com.prathosh.crawliq.crawler;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CrawledPage {
    private String url;
    private String title;
    private String text;
}
