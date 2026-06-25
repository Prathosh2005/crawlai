package com.prathosh.crawliq.crawler;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CrawledPage {
    private String url;
    private String title;
    private String text;
    private List<String> links;
}
