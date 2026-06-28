package com.prathosh.crawliq.retrieval;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StoredEmbedding {
    private String chunkId;
    private String sourceUrl;
    private String content;
    private float[] embedding;
}
