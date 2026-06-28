package com.prathosh.crawliq.embedding;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmbeddingResult {
    private String chunkId;
    private String sourceUrl;
    private int vectorDimension;
    private float[] vector;
}
