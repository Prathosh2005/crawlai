package com.prathosh.crawliq.crawler;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CrawlRequest {
    @NotBlank(message = "URL cannot be blank")
    private String url;
}
