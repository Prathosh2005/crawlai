package com.prathosh.crawliq.chunking;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChunkRequest {
    @NotBlank(message = "URL cannot be blank")
    private String url;
}
