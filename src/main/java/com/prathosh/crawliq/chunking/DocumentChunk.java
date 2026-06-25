package com.prathosh.crawliq.chunking;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentChunk {
    private String chunkId;
    private String sourceUrl;
    private String content;
}
