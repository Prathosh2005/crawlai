package com.prathosh.crawliq.crawler;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class WebCrawlerService {

    private static final int MAX_DEPTH = 2;

    @Value("${crawler.max-pages:5}")
    private int maxPages;

    public RecursiveCrawlResult crawl(String startingUrl) {
        Set<String> visitedUrls = new HashSet<>();
        List<CrawledPage> crawledPages = new ArrayList<>();
        int[] stats = new int[2]; // stats[0] = totalLinks, stats[1] = totalText
        
        String baseDomain = getDomain(startingUrl);
        
        if (baseDomain == null) {
            throw new RuntimeException("Invalid starting URL: " + startingUrl);
        }

        crawlRecursive(startingUrl, baseDomain, 0, visitedUrls, crawledPages, stats);

        if (crawledPages.size() >= maxPages) {
            log.info("==================================");
            log.info("Crawl Limit Reached");
            log.info("Pages Crawled: {} / {}", crawledPages.size(), maxPages);
            log.info("==================================");
        }

        return RecursiveCrawlResult.builder()
                .pagesCrawled(crawledPages.size())
                .totalLinksDiscovered(stats[0])
                .totalTextLength(stats[1])
                .crawledPages(crawledPages)
                .build();
    }

    private void crawlRecursive(String url, String baseDomain, int depth, Set<String> visitedUrls, List<CrawledPage> crawledPages, int[] stats) {
        if (depth > MAX_DEPTH || crawledPages.size() >= maxPages || visitedUrls.contains(url)) {
            return;
        }

        String currentDomain = getDomain(url);
        if (currentDomain == null || !currentDomain.equals(baseDomain)) {
            return;
        }

        visitedUrls.add(url);
        log.info("Crawling URL: {} at depth {}", url, depth);

        try {
            Document document = Jsoup.connect(url)
                    .userAgent("CrawlIQ-Bot/1.0")
                    .get();

            String title = document.title();
            String text = document.body().text();
            Elements links = document.select("a[href]");
            
            List<String> extractedLinks = links.stream()
                    .map(element -> element.attr("abs:href"))
                    .filter(link -> !link.isEmpty())
                    .collect(Collectors.toList());

            stats[0] += extractedLinks.size();
            stats[1] += text.length();

            CrawledPage page = CrawledPage.builder()
                    .url(url)
                    .title(title)
                    .text(text)
                    .build();

            crawledPages.add(page);

            if (crawledPages.size() >= maxPages) {
                return;
            }

            for (String link : extractedLinks) {
                String cleanLink = stripFragment(link);
                crawlRecursive(cleanLink, baseDomain, depth + 1, visitedUrls, crawledPages, stats);
            }

        } catch (IOException e) {
            log.error("Failed to crawl URL: {}", url, e);
        }
    }

    private String getDomain(String urlString) {
        try {
            URI uri = new URI(urlString);
            String host = uri.getHost();
            if (host == null) {
                return null;
            }
            host = host.toLowerCase();
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }
            return host;
        } catch (URISyntaxException e) {
            return null;
        }
    }
    
    private String stripFragment(String url) {
        int hashIndex = url.indexOf('#');
        if (hashIndex != -1) {
            return url.substring(0, hashIndex);
        }
        return url;
    }
}
