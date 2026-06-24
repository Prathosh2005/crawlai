package com.prathosh.crawliq.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WebCrawlerService {

    public CrawlResult crawl(String url) {
        try {
            Document document = Jsoup.connect(url)
                    .userAgent("CrawlIQ-Bot/1.0")
                    .get();

            String title = document.title();
            String text = document.body().text();
            Elements links = document.select("a[href]");

            return CrawlResult.builder()
                    .title(title)
                    .textLength(text.length())
                    .linksFound(links.size())
                    .build();

        } catch (IOException e) {
            throw new RuntimeException("Failed to crawl URL: " + url, e);
        }
    }
}
