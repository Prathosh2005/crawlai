package com.prathosh.crawliq.embedding;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmbeddingRequest {
    @NotBlank(message = "URL cannot be blank")
    private String url;
}
