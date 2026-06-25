package com.prathosh.crawliq.embedding;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmbeddingResponse {
    private int pagesCrawled;
    private int chunksCreated;
    private int embeddingsCreated;
    private int vectorDimension;
}
